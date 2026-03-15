import json
import re
from datetime import datetime, timedelta
from dateutil.relativedelta import relativedelta
import numpy as np
import pandas as pd
from ast import literal_eval
from collections import defaultdict

from tqdm import tqdm

# 读取CSV文件
df = pd.read_csv('processed_data.csv')
pattern = r'(\d+)(天|个月|年|小时|分钟)以前发布'

base_date = datetime(2025, 2, 27)

def convert_to_absolute_date(text):
    match = re.match(pattern, text)
    if match:
        number = int(match.group(1))
        unit = match.group(2)

        if unit == '天':
            return base_date - timedelta(days=number)
        elif unit == '个月':
            return base_date - relativedelta(months=number)
        elif unit == '年':
            return base_date - relativedelta(years=number)
        elif unit == '小时':
            return base_date - timedelta(hours=number)
    return None

all_columns_dict = defaultdict(str)

for column in df.columns:
    if column == 'time':
        for im, m in tqdm(enumerate(df['time']), total=len(df['time']), desc="Processing time column"):
            arr = literal_eval(m)[0]
            arr = arr.split('/')[1].strip()
            if arr == '刚刚发布':
                arr = str(datetime(2025, 2, 27))
            elif arr == '一年前发布':
                arr = str(datetime(2024, 2, 27))
            else:
                arr = str(convert_to_absolute_date(arr))
            df.loc[im, column] = arr
            # df[column][im] = arr

            all_columns_dict[arr] = "True"
df.to_csv("process_time.csv", index=False)
with open("all_time_format.txt", "w", encoding='utf-8') as f:
    json.dump(all_columns_dict, f, ensure_ascii=False, indent=4)
