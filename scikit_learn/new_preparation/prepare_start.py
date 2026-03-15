import json
import os

import pandas as pd
import numpy as np
print(os.getcwd())
# 读取数据
df = pd.read_csv("start.csv", encoding='utf-8')

# 初始化is_deleted列
df['is_deleted'] = 0

# 保存处理后的数据
df.to_csv("data_without_outlier.csv", index=False)