import json
import re

import numpy as np
import pandas as pd
from ast import literal_eval
from collections import defaultdict

# 读取CSV文件
df = pd.read_csv('all_data_with_time.csv')
# 去除第一列
df = df.drop(df.columns[0], axis=1)

# 保存处理后的 DataFrame 到新的 CSV 文件
df.to_csv('processed_data.csv', index=False)

all_columns_dict = []

for column in df.columns:
    if column == 'other_data':
        for m in df[column]:
            arr = literal_eval(m)[0]
            arr = [s.strip() for s in arr.split('|')]
            for index, a in enumerate(arr):

                if not index < len(all_columns_dict):
                    all_columns_dict.append(defaultdict(dict))
                all_columns_dict[index][a] = 'True'
for di in all_columns_dict:
    with open("all_dict.txt", "a", encoding='utf-8') as f:
        json.dump(di, f, ensure_ascii=False, indent=4)

all_columns_dict2 = defaultdict(str)
for column in df.columns:
    if column == 'time':
        for m in df[column]:
            arr = literal_eval(m)[0]
            arr = arr.split('/')[1].strip()
            all_columns_dict2[arr] = "True"

with open("all_time.txt", "w", encoding='utf-8') as f:
    json.dump(all_columns_dict2, f, ensure_ascii=False, indent=4)


