import json
import re
import gpt
from concurrent.futures import ThreadPoolExecutor, as_completed
import deepseek_new

# 读取文件内容并转换为列表
with open('position_list.txt', 'r', encoding='utf-8') as f:
    content = f.read()

position_array = json.loads(content)

# 每次处理100个地点
batch_size = 5


def process_batch(batch, index):
    max_retries = 5
    retry_count = 0

    while retry_count < max_retries:
        try:
            content = r"请给出下面地点的精确经纬度，至少精确到小数点后六位，严格按照输出格式" \
                      '输出格式:{"北京": {"longitude": 116.407423, "latitude": 39.904223}, "上海": {"longitude": 121.473723, "latitude": 31.230432}, "广州": {"longitude": 113.264430, "latitude": 23.129123}, ...}' \
                      f"地点:{batch}"

            # 调用API获取经纬度
            response = deepseek_new.api(content)
            match = re.search(r'{.*}', response, re.DOTALL)
            json_content = match.group(0)
            data = json.loads(json_content)

            if len(data) != batch_size:
                raise ValueError(f"Batch {index} returned {len(data)} items, expected {batch_size}")

            with open(f'tud_data2/tud{index}.json', 'w', encoding='utf-8') as f:
                json.dump(data, f, ensure_ascii=False, indent=4)

            return f"Batch {index} processed successfully"

        except Exception as e:
            retry_count += 1
            print(f"Attempt {retry_count} failed for batch {index}: {e}")
            if retry_count == max_retries:
                raise e

            # 使用线程池处理批次


with ThreadPoolExecutor(max_workers=50) as executor:
    futures = [executor.submit(process_batch, position_array[i:i + batch_size], i)
               for i in range(2910, 2911, batch_size)]

    for future in as_completed(futures):
        try:
            result = future.result()
            print(result)
        except Exception as e:
            print(f"Error processing batch: {e}")

print("结果已保存到tud_data2目录中！")