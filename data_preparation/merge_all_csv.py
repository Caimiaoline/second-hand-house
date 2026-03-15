import os
import pandas as pd

# 指定目录路径
directory_path = '.'

# 获取目录下所有CSV文件
csv_files = [f for f in os.listdir(directory_path) if f.endswith('.csv')]

# 创建一个空列表来存储数据框
dataframes = []

# 读取第一个CSV文件并保留表头
first_file = True
for csv_file in csv_files:
    file_path = os.path.join(directory_path, csv_file)
    if first_file:
        df = pd.read_csv(file_path)
        dataframes.append(df)  # 添加第一个文件的数据框
        first_file = False
    else:
        df = pd.read_csv(file_path, header=0)  # 读取后续文件，忽略表头
        dataframes.append(df.iloc[:, 1:])  # 只添加数据部分，忽略表头

# 合并所有数据框
merged_df = pd.concat(dataframes, ignore_index=True)

# 保存合并后的数据框为新的CSV文件
merged_df.to_csv('all.csv', index=False)