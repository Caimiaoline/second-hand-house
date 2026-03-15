import pandas as pd
from ast import literal_eval

from tqdm import tqdm

df = pd.read_csv("process_time.csv")

other_data = df['other_data']
hux = []
area = []
towards = []
fitment = []
floor = []
year = []
type1 = []
type2 = []

for od in tqdm(other_data, total=len(df['time']), desc="Processing time column"):
    hux.append('none')
    area.append('none')
    towards.append('none')
    fitment.append('none')
    floor.append('none')
    year.append('none')
    type1.append('none')
    type2.append('none')

    ood = literal_eval(od)[0]
    ood = [o.strip() for o in ood.split('|')]
    ll = len(ood)
    hux[-1] = ood[0]
    area[-1] = ood[1].rstrip('平米')
    towards[-1] = ood[2]
    if '年' not in ood[3]:
        if '装' in ood[3] or '毛' in ood[3]:
            fitment[-1] = ood[3]
        elif '其他' == ood[3]:
            pass
        else:
            type1[-1] = ood[3]
    else:
        year[-1] = ood[3]
    if ll > 4:
        if '楼' in ood[4] or '层' in ood[4]:
            floor[-1] = ood[4]
        else:
            exit(-99)
    if ll > 5:
        if '年' in ood[5]:
            year[-1] = ood[5]
        elif ood[5] == '暂无数据':
            pass
        else:
            if type1[-1] != 'none':
                type2[-1] = ood[5]
            else:
                type1[-1] = ood[5]
    if ll > 6:
        if '暂无数据' in ood[6]:
            pass
        else:
            if type1[-1] != 'none':
                type2[-1] = ood[6]
            else:
                type1[-1] = ood[6]
    if ll > 7:
        if type2[-1] != 'none':
            print('未知错误')
        else:
            type2[-1] = ood[7]


df['hux'] = hux
df['area'] = area
df['towards'] = towards
df['fitment'] = fitment
df['floor'] = floor
df['year'] = year
df['type1'] = type1
df['type2'] = type2
df.drop(df.columns[2], axis=1, inplace=True)
df.to_csv("process_time_other.csv",index=False)