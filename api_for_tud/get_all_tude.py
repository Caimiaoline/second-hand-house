import deepseek_new
import re
# import gpt
import json

# 读取文件内容并转换为列表
with open('position_list.txt', 'r', encoding='utf-8') as f:
    content = f.read()

position_array = json.loads(content)
# print(position_array[0:100])

# 每次处理100个地点
batch_size = 5

for i in range(10000, len(position_array), batch_size):
    batch = position_array[i:i + batch_size]
    content = r"请给出下面地点的精确经纬度，至少精确到小数点后六位，严格按照输出格式" \
              '输出格式:{"北京": {"longitude": 116.407423, "latitude": 39.904223}, "上海": {"longitude": 121.473723, "latitude": 31.230432}, "广州": {"longitude": 113.264430, "latitude": 23.129123}, ...}' \
              f"地点:{batch}"

    # 调用API获取经纬度
    response = deepseek_new.api(content)
    print(response)
    match = re.search(r'{.*}', response, re.DOTALL)
    json_content = match.group(0)
    # response = '{"北京": {"经度": 116.4074, "纬度": 39.9042}, "上海": {"经度": 121.4737, "纬度": 31.2304}, "广州": {"经度": 113.2644, "纬度": 23.1291}}'
    print(json_content)

    data = json.loads(json_content)

    # print(data)

    with open(f'tud_data/tud{i}.json', 'w', encoding='utf-8') as f:
        json.dump(data, f, ensure_ascii=False, indent=4)
    if len(data) != 1111:
        exit(-999)

print("结果已保存到tud_data目录中！")