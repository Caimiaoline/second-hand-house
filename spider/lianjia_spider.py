import asyncio
import os
import re
import time
import random
import requests
from lxml import etree
import csv
import signal
import sys
from pyppeteer import launch

def save_state_and_exit(signal, frame):
    print("\n捕获到Ctrl+C，正在保存状态并退出...\n")
    with open("config.txt", "w", encoding='utf-8') as f:
        f.write(f"{current_province_index}\n{current_district_index}\n{current_page}")
    restart_program()

def get_urls():
    try:
        with open(r'123132.txt', 'r', encoding='utf-8') as file:
            content = file.read()
    except FileNotFoundError:
        print("错误：关键配置文件 '123132.txt' 未找到")
    except IOError:
        print("错误：无法读取配置文件 '123132.txt'。")
    except UnicodeDecodeError:
        print("错误：配置文件 '123132.txt' 的编码格式不正确。")
    except Exception as e:
        print(f"发生未知错误: {e}")
    # 使用正则表达式匹配省份和城市数据
    pattern = r'<div class="city_list_tit c_b">(.*?)</div>\s*<ul>(.*?)</ul>'
    matches = re.findall(pattern, content, re.DOTALL)
    result = []

    for province, cities in matches:
        # 初始化省份字典
        province_dict = {'province': province, 'cities': {}}

        # 匹配城市名和URL
        city_pattern = r'<li><a href="(.*?)">(.*?)</a></li>'
        city_matches = re.findall(city_pattern, cities)

        # 将城市名和URL存入省份字典
        for url, city in city_matches:
            province_dict['cities'][city] = url

            # 将省份字典存入结果数组
        result.append(province_dict)
    # print(result)
    return result


async def scrape_and_save_data(urls, config):
    print("正在启动浏览器...")
    appdata_dir = os.path.expandvars("%APPDATA%").split('\\')
    appdata_dir[-1] = ''
    appdata_dir = '\\'.join(appdata_dir)
    user_dir = fr"user-data-dir={appdata_dir}Local\Google\Chrome\User Data"
    browser = await launch(headless=False,
                           userDataDir=user_dir,
                           executablePath=r'C:\Program Files\Google\Chrome\Application\chrome.exe')
    print("浏览器启动成功")
    print("正在打开新页面...")
    new_page = await browser.newPage()
    print("新页面打开成功")

    iii = 0
    global current_province_index, current_district_index, current_page
    total_pages = 100
    csv_headers = ['title', 'price', 'position', 'other_data', 'time', 'province', 'district']
    print("-------------------------")

    for index1, url in enumerate(urls):
        current_province_index = str(index1)
        if index1 < int(config[0]):
            continue
        print(f"index1 = {index1}, url = {url}")
        province = url['province']
        districts = url['cities']
        for index2, (district, district_url) in enumerate(districts.items()):
            current_district_index = str(index2)
            if index2 < int(config[1]):
                continue
            print(f"index2 = {index2}, district_url = {district_url}")
            try:
                requests.get(url=district_url, headers=headers)
            except requests.exceptions.RequestException as e:
                print(f"请求失败: {e}")
                continue

            for page in range(int(config[2]), total_pages + 1):
                # print(f"page = {page}")
                current_page = str(page)
                try:
                    u = f"{district_url}ershoufang/pg{page}"
                    print(u)
                    # 访问目标URL
                    await new_page.goto(u, {'waitUntil': 'domcontentloaded'})
                    if iii == 0:
                        time.sleep(5)
                        iii = 1

                    time.sleep(random.uniform(0, 0.1))
                    html_content = await new_page.content()
                except requests.exceptions.RequestException as e:
                    print(f"请求失败: {e}")
                    continue



                et = etree.HTML(html_content)
                # print(html_content)
                doc = et.xpath('//*[@id="content"]/div[1]/ul/li')

                list_1 = []
                if len(doc) == 0:
                    await browser.close()
                    data = [str(index1), str(index2), str(page)]
                    with open("config.txt", "w", encoding='utf-8') as f:
                        for line in data:
                            f.write(line + "\n")
                    await browser.close()
                    restart_program()
                for li in doc:
                    title = li.xpath('.//div[@class="title"]/a/text()')[0]
                    price = li.xpath('.//div[@class="totalPrice totalPrice2"]/span/text()')[0]
                    position = li.xpath('.//div[@class="positionInfo"]/a/text()')
                    other_data = li.xpath('.//div[@class="address"]//div[@class="houseInfo"]/text()')
                    time_data = li.xpath('.//div[@class="followInfo"]/text()')
                    list_1.append([title, price, position, other_data, time_data ,province, district])

                with open('ershoufang.csv', mode='a', encoding='utf-8', newline='') as file:
                    csv_writer = csv.writer(file)
                    if os.path.getsize('ershoufang.csv') == 0:
                        csv_writer.writerow(csv_headers)
                    csv_writer.writerows(list_1)
            data = [str(index1), str(index2 + 1), '1']
            config[2] = '1'
            with open("config.txt", "w", encoding='utf-8') as f:
                for line in data:
                    f.write(line + "\n")
        data = [str(index1 + 1), '0', '1']
        config[1] = 0
        with open("config.txt", "w", encoding='utf-8') as f:
            for line in data:
                f.write(line + "\n")
    await browser.close()

def restart_program():
    python = sys.executable
    os.execl(python, python, *sys.argv)

def get_config():
    try:
        with open("config.txt", "r", encoding='utf-8') as f:
            lines = [line.rstrip('\n') for line in f.readlines()]
    except FileNotFoundError:
        print("错误：配置文件 'config.txt' 未找到，应包含三行，依次为省份编号、城市编号、页码编号")
    except IOError:
        print("错误：无法读取配置文件 'config.txt'。")
    except UnicodeDecodeError:
        print("错误：配置文件 'config.txt' 的编码格式不正确。")
    except Exception as e:
        print(f"发生未知错误: {e}")
    if len(lines) < 3:
        print("配置文件config.txt有误，应该依次为省份编号、城市编号、页码编号")
        exit(-888)
    return lines



# signal.signal(signal.SIGINT, save_state_and_exit)
signals_to_catch = [signal.SIGINT, signal.SIGTERM]
for sig in signals_to_catch:
    signal.signal(sig, save_state_and_exit)

# 定义用于ping的请求头
headers = {
    'User-Agent': 'Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/133.0.0.0 Safari/537.36 Edg/133.0.0.0',
    'Accept': 'text/html,application/xhtml+xml,application/xml;q=0.9,image/avif,image/webp,image/apng,*/*;q=0.8,application/signed-exchange;v=b3;q=0.7',
    'Accept-Encoding': 'gzip, deflate, br, zstd',
    'Accept-Language': 'zh-CN,zh;q=0.9',
    'Cache-Control': 'no-cache',
    'Connection': 'keep-alive',
    'Pragma': 'no-cache',
    'Sec-Fetch-Dest': 'document',
    'Sec-Fetch-Mode': 'navigate',
    'Sec-Fetch-Site': 'same-site',
    'Sec-Fetch-User': '?1',
    'Upgrade-Insecure-Requests': '1',
    'Cookie': 'lianjia_uuid=3248fac2-6b9a-49de-ba98-26124ea172a1; Hm_lvt_46bf127ac9b856df503ec2dbf942b67e=1740538945; HMACCOUNT=8F57C54F8BBB4F51; sajssdk_2015_cross_new_user=1; _jzqc=1; _jzqckmp=1; _qzjc=1; _ga=GA1.2.1810724707.1740538958; _gid=GA1.2.1685013466.1740538958; sensorsdata2015jssdkcross=%7B%22distinct_id%22%3A%2219540349d91b54-01f9b65cc9892b-4c657b58-1474560-19540349d9211eb%22%2C%22%24device_id%22%3A%2219540349d91b54-01f9b65cc9892b-4c657b58-1474560-19540349d9211eb%22%2C%22props%22%3A%7B%22%24latest_traffic_source_type%22%3A%22%E7%9B%B4%E6%8E%A5%E6%B5%81%E9%87%8F%22%2C%22%24latest_referrer%22%3A%22%22%2C%22%24latest_referrer_host%22%3A%22%22%2C%22%24latest_search_keyword%22%3A%22%E6%9C%AA%E5%8F%96%E5%88%B0%E5%80%BC_%E7%9B%B4%E6%8E%A5%E6%89%93%E5%BC%80%22%7D%7D; _ga_NKBFZ7NGRV=GS1.2.1740538987.1.0.1740538987.0.0.0; _ga_XLL3Z3LPTW=GS1.2.1740538987.1.0.1740538987.0.0.0; crosSdkDT2019DeviceId=-7k24q6-o3lzyu-thoqs7nn6d494ib-m7i1vpg81; login_ucid=2000000468209705; lianjia_token=2.00152ab3b243498e7704879a834e8a63c1; lianjia_token_secure=2.00152ab3b243498e7704879a834e8a63c1; security_ticket=epakr8N4FcXPgdTzFSZ30TZGDPpA1+Utm93o90GIBS1h09VcjzsblcRcFWP1HvYK5rC6KFo4WiMXOIwM2pwL6MJrwuswK2Q9krZo7TUNCdZ7cX0pMCEg9XVq5lq9LJUkGjblNrpeSbx18LPcYGLeZLWQYe9sZeDbLXAL5tV2gFA=; lfrc_=80c23d87-953f-491b-a63c-080c881290bf; _ga_TJZVFLS7KV=GS1.2.1740538990.1.1.1740540695.0.0.0; _ga_WLZSQZX7DE=GS1.2.1740538990.1.1.1740540695.0.0.0; _ga_DX18CJBZRT=GS1.2.1740539468.1.1.1740542642.0.0.0; _ga_EYZV9X59TQ=GS1.2.1740539468.1.1.1740542642.0.0.0; lianjia_ssid=3b683561-8162-40f6-8042-00bc84a73c4c; select_city=110000; _jzqa=1.1602550611340243200.1740538945.1740538945.1740546851.2; _jzqx=1.1740546851.1740546851.1.jzqsr=hip%2Elianjia%2Ecom|jzqct=/.-; hip=BW2vpJF1n_LIfLlTSlstPZ4Gd5PXKyjWspz-KBWdaHYh2HHeXghPs9MS4_L5obIfswUQZjZ2qhFmEvlMd-1bOQ4CZo7I2RvD-TDPZzhQPa4JuNGRJIUVMI4_T1lORFrTfh2iuGU2kOaeNsWrfbQcFAcDntzVTQJFD8vMT9IV5OUZ5ZNfmOGPRikhvg%3D%3D; Hm_lpvt_46bf127ac9b856df503ec2dbf942b67e=1740547103; _jzqb=1.3.10.1740546851.1; _qzja=1.1717136561.1740538945051.1740541939492.1740546851031.1740546980588.1740547103453.0.0.0.7.3; _qzjb=1.1740546851031.3.0.0.0; _qzjto=7.3.0; srcid=eyJ0Ijoie1wiZGF0YVwiOlwiYzFmOTMwYTk3NjZjNDk1NDNjZTFjMjIzNjIwNGU3MzZkYWQ4ZGY0ZTAyMThmNmI0MDQyNTcxZmQwZTFjMmM1OGQwZGEwZjdkNzQxMjYxNjEwZmU2ZDMwMmE5YWM4NmFiM2UwZThlMDA4Y2UwZjRkMTg0MTEwZmFmZTcyOWYyNzQ3YjU0MTQ3MGMyNmM5Yjc3NDhjZmI1MjI1YWE2NjE0MTNhZWZkNDBlM2I5ZGExNTk2ODg0MzJmMDA5N2Q3NTkwZDJiMzU0MjI3YzI0NzBmNjE3NDJmZjlkMTkyMjY5MWNhNjBlMjAwYzYyODczOWRiMzU4NTc4Y2UxMzcyZjI2ZFwiLFwia2V5X2lkXCI6XCIxXCIsXCJzaWduXCI6XCI1MjE4ZGE2Y1wifSIsInIiOiJodHRwczovL2JqLmxpYW5qaWEuY29tL2Vyc2hvdWZhbmcvcGcxLyIsIm9zIjoid2ViIiwidiI6IjAuMSJ9; _gat=1; _gat_past=1; _gat_global=1; _gat_new_global=1; _gat_dianpu_agent=1; _ga_KJTRWRHDL1=GS1.2.1740546870.3.1.1740547116.0.0.0; _ga_QJN1VP0CMS=GS1.2.1740546870.3.1.1740547116.0.0.0'
}

outer_urls = get_urls()
outer_config = get_config()
current_province_index = outer_config[0]
current_district_index = outer_config[1]
current_page = outer_config[2]

# scrape_and_save_data(outer_urls, outer_config)
try:
    asyncio.get_event_loop().run_until_complete(scrape_and_save_data(outer_urls, outer_config))
except Exception as e:
    print(f"发生异常: {e}")
    with open("config.txt", "w", encoding='utf-8') as f:
        f.write(f"{current_province_index}\n{current_district_index}\n{current_page}")
    restart_program()

