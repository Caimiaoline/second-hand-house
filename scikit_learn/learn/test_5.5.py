import numpy as np
import pandas as pd
import joblib
import tensorflow as tf
from sklearn.base import BaseEstimator, TransformerMixin
from sklearn.preprocessing import StandardScaler, RobustScaler, PolynomialFeatures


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


def load_preprocessor(path='advanced_preprocessor.pkl'):
    """
    加载预处理器
    """
    try:
        preprocessor = joblib.load(path)
        return preprocessor
    except Exception as e:
        print(f"预处理器加载失败: {e}")
        raise


def load_model(path='price_per_sqm_model.h5'):
    """
    加载训练好的模型
    """
    try:
        model = tf.keras.models.load_model(path)
        return model
    except Exception as e:
        print(f"模型加载失败: {e}")
        raise


def preprocess_price_per_sqm(data):
    """
    计算每平方米价格并预处理数据
    """
    # 计算每平方米价格
    data['price_per_sqm'] = data['price'] / data['area']

    # 移除原始价格和面积列
    data = data.drop(['price', 'area'], axis=1)

    return data


def predict_house_prices(test_data_path='new_data.csv', output_path='predictions.csv'):
    """
    预测房价并保存结果
    """
    # 加载测试数据
    test_data = pd.read_csv(test_data_path)

    # 预处理数据
    processed_test_data = preprocess_price_per_sqm(test_data)

    # 准备特征数据
    X_test = processed_test_data.drop('price_per_sqm', axis=1)

    # 加载预处理器和模型
    preprocessor = load_preprocessor()
    model = load_model()

    # 数据转换
    X_test_processed = preprocessor.transform(X_test)

    # 预测（对数变换）
    y_pred_log = model.predict(X_test_processed)

    # 恢复实际价格
    y_pred = np.expm1(y_pred_log)

    # 构建结果DataFrame
    results = test_data.copy()
    results['predicted_price_per_sqm'] = y_pred
    results['predicted_total_price'] = results['predicted_price_per_sqm'] * results['area']

    # 保存结果
    results.to_csv(output_path, index=False)

    # 打印基本统计信息
    print("预测结果统计:")
    print(results[['predicted_price_per_sqm', 'predicted_total_price']].describe())

    return results


def main():
    try:
        predict_house_prices(test_data_path='scikit_learn_data.csv')
    except Exception as e:
        print(f"预测过程发生错误: {e}")


if __name__ == "__main__":
    main()