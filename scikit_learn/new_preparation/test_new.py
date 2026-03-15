import numpy as np
import pandas as pd
import joblib
import tensorflow as tf
from keras.src.saving import register_keras_serializable
from sklearn.base import BaseEstimator, TransformerMixin
from sklearn.preprocessing import OneHotEncoder, RobustScaler, PolynomialFeatures, StandardScaler
from sklearn.compose import ColumnTransformer

class WeightedFeatureTransformer(BaseEstimator, TransformerMixin):
    def __init__(
            self,
            scaler='robust',
            poly_degree=2,
            importance_weight=1.0,
            regularization_weight=0.1,
            opposite_feature=False
    ):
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

# 加载测试数据
# 定义mse函数并注册为可序列化
def mse(y_true, y_pred):
    return tf.keras.losses.mean_squared_error(y_true, y_pred)
tf.keras.utils.get_custom_objects()['mse'] = mse
# 加载测试数据
def load_test_data(file_path):
    return pd.read_csv(file_path)

# 加载预处理器和模型
def load_preprocessor_and_model(preprocessor_path, model_path):
    preprocessor = joblib.load(preprocessor_path)
    # 使用custom_objects参数传递mse函数
    model = tf.keras.models.load_model(
        model_path,
        custom_objects={'mse': mse}
    )
    return preprocessor, model

def add_geo_cluster(data):
    kmeans = joblib.load('kmeans_model.pkl')
    data['geo_cluster'] = kmeans.predict(data[['longitude', 'latitude']])
    return data
# 数据预处理
def preprocess_test_data(data, preprocessor):
    return preprocessor.transform(data)

def preprocess_price_per_sqm(data):
    # 计算每平方米价格
    data['price_per_sqm'] = data['price'] / data['area']

    # 移除原始价格和面积列
    data = data.drop(['price'], axis=1)

    return data

# 预测
def predict(model, processed_data):
    y_pred_log = model.predict(processed_data)
    return np.expm1(y_pred_log)

# 主函数
def main(test_data_path, preprocessor_path, model_path, output_path):
    # 加载测试数据
    test_data = load_test_data(test_data_path)

    test_data = add_geo_cluster(test_data)
    test_data = preprocess_price_per_sqm(test_data)


    # 加载预处理器和模型
    preprocessor, model = load_preprocessor_and_model(preprocessor_path, model_path)

    # 数据预处理
    processed_data = preprocess_test_data(test_data, preprocessor)

    # 预测
    predictions = predict(model, processed_data)

    # 输出结果
    test_data['predicted_price_per_sqm'] = predictions
    test_data.to_csv(output_path, index=False)
    print(f"预测结果已保存到 {output_path}")

if __name__ == "__main__":
    test_data = 'end.csv'
    preprocessor = 'advanced_preprocessor.pkl'
    model = 'price_per_sqm_model.h5'
    output = 'predicted_results.csv'

    # 执行主函数
    main(test_data, preprocessor, model, output)