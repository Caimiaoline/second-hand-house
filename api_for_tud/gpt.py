from openai import OpenAI

def api(content):
    client = OpenAI(
        base_url='https://www.apigptopen.xyz/v1',
        # sk-xxx替换为自己的key
        api_key='sk-b7j3W5hjNRgG8ZDXXvYMcar3Jc9ZQCw0Hm0pECyjxsKEfZvn'
    )
    sys_content = "严格按照用户要求的输出格式给出答案，并且一定是完整答案，不要任何的省略"
    completion = client.chat.completions.create(
        model="gpt-4o",
        messages=[
            {"role": "system", "content": f"{sys_content}"},
            {"role": "user", "content": f"{content}"}
        ]
    )

    # all_data = []
    # for chunk in completion:
    #     all_data.append(chunk.choices[0].delta.content)
    # all_data = [chunk for chunk in all_data if chunk is not None]
    # all_data = ''.join(all_data)
    return completion.choices[0].message.content

