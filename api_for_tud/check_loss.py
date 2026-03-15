import os

# 指定目录路径
directory = 'all_tude_data'

# 生成完整的索引列表
full_indices = set(range(0, 96481, 5))

# 获取目录中所有文件的索引
existing_indices = set()
for filename in os.listdir(directory):
    if filename.endswith('.json'):
        try:
            index = int(filename.split('.')[0].lstrip('tud'))
            existing_indices.add(index)
        except ValueError:
            # 如果文件名不是数字，跳过
            continue

# 找出缺失的索引
missing_indices = full_indices - existing_indices

# 输出缺失的索引
print("缺失的索引：", sorted(missing_indices))