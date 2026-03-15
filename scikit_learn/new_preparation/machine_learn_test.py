
import os
import joblib
import pandas as pd
import numpy as np


def add_predictions_to_csv(input_csv_path, model_dir='house_price_model', output_csv_path='output.csv'):
    """
    将模型预测结果添加为CSV文件的新列

    参数:
    input_csv_path: 输入的原始CSV文件路径
    model_dir: 模型所在目录
    output_csv_path: 输出CSV文件路径，默认为在原文件同目录下

    返回:
    更新后的DataFrame
    """
    # 1. 加载模型和标量器
    try:
        model = joblib.load(os.path.join('full_data_model.joblib'))
        scaler = joblib.load(os.path.join('full_data_scaler.joblib'))
    except Exception as e:
        print(f"模型加载失败: {e}")
        return None

    # 2. 读取原始数据
    try:
        df = pd.read_csv(input_csv_path, low_memory=False)
        print(f"成功加载数据，总样本数: {len(df)}")
    except Exception as e:
        print(f"数据加载失败: {e}")
        return None

    # 3. 数据预处理（与训练时保持一致）
    # 注意：这里假设需要删除'price'列，并创建'price_per_sqm'
    original_columns = df.columns.tolist()

    # 如果存在price列，则计算price_per_sqm
    if 'price' in df.columns and 'area' in df.columns:
        df['price_per_sqm'] = df['price'] / df['area']
        df = df.drop(['price'], axis=1)

    df = df.drop(['position'], axis=1)
    # 4. 准备预测数据
    # 排除目标列（如果存在）
    X_predict = df.drop('price_per_sqm', axis=1) if 'price_per_sqm' in df.columns else df

    # 5. 数据标准化
    X_predict_scaled = scaler.transform(X_predict)

    # 6. 模型预测
    predictions = model.predict(X_predict_scaled)

    # 7. 将预测结果添加到原始DataFrame
    df['predicted_price_per_sqm'] = predictions

    # 8. 如果原始数据有price列，计算预测的总价
    if 'area' in df.columns:
        df['predicted_price'] = df['predicted_price_per_sqm'] * df['area']

    # 9. 确定输出路径
    if output_csv_path is None:
        # 如果没有指定输出路径，在原文件目录生成
        base_name = os.path.basename(input_csv_path)
        output_csv_path = os.path.join(
            os.path.dirname(input_csv_path),
            f'predicted_{base_name}'
        )

    # 10. 保存更新后的数据
    try:
        df.to_csv(output_csv_path, index=False)
        print(f"预测结果已保存到: {output_csv_path}")
    except Exception as e:
        print(f"保存文件失败: {e}")

    # 11. 打印预测摘要
    print("\n预测结果摘要:")
    print(f"平均预测每平米价格: {df['predicted_price_per_sqm'].mean():.2f}")
    print(f"预测每平米价格标准差: {df['predicted_price_per_sqm'].std():.2f}")

    if 'predicted_price' in df.columns:
        print(f"平均预测总价: {df['predicted_price'].mean():.2f}")
        print(f"预测总价标准差: {df['predicted_price'].std():.2f}")

    return df


# 主执行入口
if __name__ == '__main__':
    result_df = add_predictions_to_csv('end.csv')
