import json
import pandas as pd
from tqdm import tqdm

longitude = []
latitude = []

position_set = set()
with open("all.json", 'r', encoding='utf-8') as f:
    all_kv = json.load(f)

df = pd.read_csv("process_time_other_position.csv")

for index, position in enumerate(df['position']):
    if '苏宁生活广场' in position and '雅悦-新亚' in position:
        df.loc[index, "position"] = position = '苏宁生活广场-雅悦-新亚'
    elif '侨丰' in position and '兰亭书苑-樊西商圈' in position:
        df.loc[index, "position"] = position = '侨丰-兰亭书苑-樊西商圈'
    if position in all_kv:
        tud = all_kv[position]
        # print(tud)
        longitude.append(tud['longitude'])
        latitude.append(tud['latitude'])
    else:
        # print(position)
        position_set.add(position)
        exit(-999)

print(position_set)
print(f"all_loss = {len(position_set)}")
df['longitude'] = longitude
df['latitude'] = latitude
df.to_csv("process_all_with_tud.csv", index=False)