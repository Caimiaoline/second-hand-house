import numpy as np
import pandas as pd
import joblib
import tensorflow as tf
from sklearn.base import BaseEstimator, TransformerMixin
from sklearn.preprocessing import StandardScaler, RobustScaler, OneHotEncoder, PolynomialFeatures
from sklearn.compose import ColumnTransformer
from sklearn.pipeline import Pipeline
from sklearn.model_selection import train_test_split
from tensorflow.keras.models import Sequential
from tensorflow.keras.layers import Dense, Dropout, BatchNormalization, Add
from tensorflow.keras.callbacks import EarlyStopping, LearningRateScheduler
from tensorflow.keras.regularizers import l1_l2
from tensorflow.keras.losses import Huber
import matplotlib.pyplot as plt

# 高级特征分类和重要性字典
feature_config = {
    # 特征类型
    'type': {
        'label': ['price_per_sqm'],  # 更新为每平方米价格
        'categorical': ['towards', 'fitment', 'floor_type', 'type1', 'floor'],  # 分类特征
        'numerical': ['longitude', 'latitude', 'room', 'hall'],  # 移除area
        'opposite_value': ['longitude', 'latitude']  # 对值特征
    },

    # 特征重要性
    'importance': {
        'important': ['longitude', 'latitude'],  # 重要特征
        'secondary': ['fitment'],  # 次要特征
        'weak': ['room', 'type1'],  # 弱影响特征
        'last': ['floor', 'floor_type']
    }
}


class WeightedFeatureTransformer(BaseEstimator, TransformerMixin):
    def __init__(
            self,
            scaler='robust',
            poly_degree=2,
            importance_weight=1.0,
            regularization_weight=0.1,
            opposite_feature=False
    ):
        """
        带权重的特征转换器
        """
        self.scaler_type = scaler
        self.poly_degree = poly_degree
        self.importance_weight = importance_weight
        self.regularization_weight = regularization_weight
        self.opposite_feature = opposite_feature

        self.scaler = RobustScaler() if scaler == 'robust' else StandardScaler()
        self.poly = PolynomialFeatures(degree=poly_degree, include_bias=False) if poly_degree > 1 else None

    def get_params(self, deep=True):
        return {
            'scaler': self.scaler_type,
            'poly_degree': self.poly_degree,
            'importance_weight': self.importance_weight,
            'regularization_weight': self.regularization_weight,
            'opposite_feature': self.opposite_feature
        }

    def set_params(self, **parameters):
        for parameter, value in parameters.items():
            setattr(self, parameter, value)

        self.scaler = RobustScaler() if self.scaler_type == 'robust' else StandardScaler()
        self.poly = PolynomialFeatures(degree=self.poly_degree, include_bias=False) if self.poly_degree > 1 else None

        return self

    def fit(self, X, y=None):
        X_transformed = -X if self.opposite_feature else X
        self.scaler.fit(X_transformed)

        if self.poly:
            scaled_data = self.scaler.transform(X_transformed)
            self.poly.fit(scaled_data)

        return self

    def transform(self, X):
        X_transformed = -X if self.opposite_feature else X
        scaled_data = self.scaler.transform(X_transformed)

        if self.poly:
            scaled_data = self.poly.transform(scaled_data)

        return scaled_data * np.sqrt(self.importance_weight)


def advanced_feature_preprocessor(feature_config):
    """
    高级特征预处理器
    """
    transformers = []

    importance_weight_map = {
        'important': {
            'scaler': 'robust',
            'poly_degree': 2,
            'importance_weight': 0.8,
            'regularization_weight': 0.8
        },
        'secondary': {
            'scaler': 'robust',
            'poly_degree': 1,
            'importance_weight': 0.2,
            'regularization_weight': 0.2
        },
        'weak': {
            'scaler': 'standard',
            'poly_degree': 1,
            'importance_weight': 0.2,
            'regularization_weight': 0.1
        },
        'last': {
            'scaler': 'standard',
            'poly_degree': 3,
            'importance_weight': 0.1,
            'regularization_weight': 0.1
        }
    }

    opposite_value_features = feature_config['type'].get('opposite_value', [])

    for importance_level, features in feature_config['importance'].items():
        numerical_features = [
            f for f in features
            if f in feature_config['type'].get('numerical', [])
        ]

        if numerical_features:
            config = importance_weight_map[importance_level]

            for feature in numerical_features:
                transformers.append((
                    f'{feature}_transformer',
                    WeightedFeatureTransformer(
                        scaler=config['scaler'],
                        poly_degree=config['poly_degree'],
                        importance_weight=config['importance_weight'],
                        regularization_weight=config['regularization_weight'],
                        opposite_feature=feature in opposite_value_features
                    ),
                    [feature]
                ))

    categorical_features = feature_config['type'].get('categorical', [])
    transformers.append((
        'categorical',
        OneHotEncoder(handle_unknown='ignore'),
        categorical_features
    ))

    return ColumnTransformer(transformers=transformers)


def custom_model_builder(input_shape, feature_config):
    """
    构建支持多维度特征处理的神经网络
    """
    inputs = tf.keras.Input(shape=(input_shape,))

    x = Dense(256,
              activation='selu',
              kernel_initializer='lecun_normal',
              kernel_regularizer=l1_l2(
                  l1=1e-5,
                  l2=1e-4 * (0.7 if 'secondary' in str(feature_config['importance']) else 1.0)
              ))(inputs)

    x = BatchNormalization()(x)
    x = Dropout(0.4)(x)

    residual = x
    x = Dense(256,
              activation='selu',
              kernel_regularizer=l1_l2(l1=1e-5, l2=1e-4))(x)
    x = BatchNormalization()(x)
    x = Add()([x, residual])

    x = Dense(128,
              activation='selu',
              kernel_regularizer=l1_l2(l1=1e-5, l2=1e-4))(x)
    x = BatchNormalization()(x)
    x = Dropout(0.3)(x)

    x = Dense(64,
              activation='selu',
              kernel_regularizer=l1_l2(l1=1e-5, l2=1e-4))(x)
    x = Dropout(0.2)(x)

    outputs = Dense(1, activation='linear')(x)

    model = tf.keras.Model(inputs=inputs, outputs=outputs)

    optimizer = tf.keras.optimizers.AdamW(
        learning_rate=1e-3,
        weight_decay=1e-5
    )

    model.compile(
        optimizer=optimizer,
        loss=Huber(delta=1.0),
        metrics=['mae']
    )

    return model


def preprocess_price_per_sqm(data):
    """
    计算每平方米价格并预处理数据
    """
    # 计算每平方米价格
    data['price_per_sqm'] = data['price'] / data['area']

    # 移除原始价格和面积列
    data = data.drop(['price', 'area'], axis=1)

    return data


def main():
    # 数据加载
    data = pd.read_csv('scikit_learn_data.csv')

    # 预处理得到每平方米价格数据
    processed_data = preprocess_price_per_sqm(data)

    # 目标变量处理
    X = processed_data.drop(feature_config['type']['label'], axis=1)
    y = processed_data[feature_config['type']['label']]

    # 对数变换
    y_log = np.log1p(y)

    # 数据分割
    X_train, X_test, y_train, y_test = train_test_split(X, y_log, test_size=0.2, random_state=42)

    # 高级预处理
    preprocessor = advanced_feature_preprocessor(feature_config)

    # 数据转换
    X_train_processed = preprocessor.fit_transform(X_train)
    X_test_processed = preprocessor.transform(X_test)

    # 保存预处理器
    joblib.dump(preprocessor, 'advanced_preprocessor.pkl')

    # 模型构建
    model = custom_model_builder(X_train_processed.shape[1], feature_config)

    # 训练配置
    lr_scheduler = LearningRateScheduler(lambda epoch: 1e-3 * (0.5 ** (epoch // 10)))

    early_stopping = EarlyStopping(
        monitor='val_loss',
        patience=20,
        restore_best_weights=True
    )

    # 模型训练
    history = model.fit(
        X_train_processed, y_train,
        validation_split=0.2,
        epochs=300,
        batch_size=64,
        callbacks=[lr_scheduler, early_stopping]
    )

    # 模型评估
    test_loss = model.evaluate(X_test_processed, y_test)
    print(f'Test Loss: {test_loss}')

    # 模型保存
    model.save('price_per_sqm_model.h5')

    # 学习曲线可视化
    plt.figure(figsize=(12, 4))
    plt.subplot(121)
    plt.plot(history.history['loss'], label='Train Loss')
    plt.plot(history.history['val_loss'], label='Val Loss')
    plt.title('Loss Curve')
    plt.legend()

    plt.subplot(122)
    plt.plot(history.history['mae'], label='Train MAE')
    plt.plot(history.history['val_mae'], label='Val MAE')
    plt.title('MAE Curve')
    plt.legend()

    plt.tight_layout()
    plt.savefig('price_per_sqm_learning_curve.png')

    # 预测结果恢复
    y_pred_log = model.predict(X_test_processed)
    y_pred = np.expm1(y_pred_log)
    print("预测的每平方米价格:", y_pred[:10])


if __name__ == "__main__":
    main()
