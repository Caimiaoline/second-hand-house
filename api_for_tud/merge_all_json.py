import json
import os
import glob

# 初始化一个空字典来存储所有数据
all_data = {}

# 遍历当前目录下的所有JSON文件
for filename in glob.glob("all_tude_data/*.json"):
    with open(filename, 'r', encoding='utf-8') as file:
        # 读取JSON文件内容并加载为字典
        data = json.load(file)
        # 将当前文件的数据合并到all_data中
        all_data.update(data)

# 将合并后的数据写入新的JSON文件
with open('all.json', 'w', encoding='utf-8') as file:
    json.dump(all_data, file, ensure_ascii=False, indent=4)

print("所有JSON文件已成功合并到all.json中。")