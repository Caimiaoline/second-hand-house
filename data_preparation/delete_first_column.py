import pandas as pd

# 读取CSV文件
df = pd.read_csv('all_data_with_time.csv')
# 去除第一列
df = df.drop(df.columns[0], axis=1)

# 保存处理后的 DataFrame 到新的 CSV 文件
df.to_csv('processed_data.csv', index=False)