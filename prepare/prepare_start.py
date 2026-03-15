import json
import pandas as pd
import numpy as np

# 读取数据
df = pd.read_csv("start.csv", encoding='utf-8')

# 初始化is_deleted列
df['is_deleted'] = 0

# 加载城市数据
with open("cities.json", 'r', encoding='utf-8') as f:
    cities_json = json.load(f)


def process_city_outliers(group):
    city = group.name
    city_data = cities_json[city]

    # 创建布尔掩码
    longitude_mask = (
            (group['longitude'] < city_data['longitude_range'][0] - 1) |
            (group['longitude'] > city_data['longitude_range'][1] + 1)
    )
    latitude_mask = (
            (group['latitude'] < city_data['latitude_range'][0] - 1) |
            (group['latitude'] > city_data['latitude_range'][1] + 1)
    )

    # 标记异常值
    group.loc[longitude_mask | latitude_mask, 'is_deleted'] = 1

    return group


# 使用分组处理
df = df.groupby('district', group_keys=False).apply(process_city_outliers)

# 统计异常值
all_outlier = (df['is_deleted'] == 1).sum()
city_normal = (df['is_deleted'] == 0).sum()

print(f"Total outliers: {all_outlier}")
print(f"Normal data points: {city_normal}")

# 保存处理后的数据
df.to_csv("data_without_outlier.csv", index=False)