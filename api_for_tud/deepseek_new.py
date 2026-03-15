from openai import OpenAI
import sys

client = OpenAI(
    #api_key="sk-91VkW6TZb35lRShorYqCCdKoKp4RWqUSoGCVjN8ZzICBx2Jk",
    api_key="sk-9fHoqqvFxqAy3QTZ4G1hngh7kdkdprx6iOf4vNcsFFlq2MJh",
    base_url="https://www.apigptopen.xyz/v1"
)


def api(content):
    # print()

    # 这里是系统提示词
    sys_content = "严格按照用户要求的输出格式给出答案，并且一定是完整答案，不要任何的省略，精度也要精准保留"
    response = client.chat.completions.create(
        messages=[
            # 把系统提示词传进来sysContent
            {'role': 'system', 'content': sys_content},
            # 把用户提示词传进来content
            {'role': 'user', 'content': content},
        ],
        # 这是模型
        model='deepseek-v3',  # 上面写了可以调用的模型
        # stream=True,
        temperature=0.1
    )
    res = response.choices[0].message.content
    # all_data_format = remove_html_tags(res)
    return res


def process_input():
    # 明确读取和处理输入
    input_bytes = sys.stdin.buffer.read()
    input_str = input_bytes.decode('utf-8', errors='replace')
    return input_str.strip().split()


if __name__ == '__main__':
    content = "请给出下面地点的精确经纬度，至少精确到小数点后六位，严格按照输出格式" \
              "输出格式:[经度1_维度1,经度2_纬度2,...]:".encode('utf-8')
    address = process_input()[0]
    data = (content.decode('utf-8') + address)
    result = api(data)
    sys.stdout.buffer.write(result.encode('utf-8'))
    sys.stdout.buffer.flush()