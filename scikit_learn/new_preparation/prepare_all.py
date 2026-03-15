import pandas as pd
import re
from tqdm import tqdm


def calculate_building_height(floor_value):
    t = 0
    total_height = 0.0
    is_matched = 0

    type_layer_match = re.search(r"([低中高])层\（共(\d+)层\）", floor_value)
    if type_layer_match and not is_matched:
        is_matched = 1
        layer_type = type_layer_match.group(1)
        if layer_type == '高':
            t = 7
        elif layer_type == '中':
            t = 8
        else:
            t = 9
        layers = int(type_layer_match.group(2))
        total_height = layers
        return total_height, t

    type_layer_match = re.search(r"([低中高])楼层\(共(\d+)层\)", floor_value)
    if type_layer_match and not is_matched:
        is_matched = 1
        layer_type = type_layer_match.group(1)
        if layer_type == '高':
            t = 7
        elif layer_type == '中':
            t = 8
        else:
            t = 9
        layers = int(type_layer_match.group(2))
        total_height = layers
        return total_height, t

    down_layer_match = re.search(r"下叠\(共(\d+)层\)", floor_value)
    if down_layer_match and not is_matched:
        t = 1
        is_matched = 1
        layers = int(down_layer_match.group(1))
        total_height = layers
        return total_height, t

    down_layer_match = re.search(r"地下室\(共(\d+)层\)", floor_value)
    if down_layer_match and not is_matched:
        t = 2
        is_matched = 1
        layers = int(down_layer_match.group(1))
        total_height = layers
        return total_height, t

    down_layer_match = re.search(r"顶层\(共(\d+)层\)", floor_value)
    if down_layer_match and not is_matched:
        t = 3
        is_matched = 1
        layers = int(down_layer_match.group(1))
        total_height = layers
        return total_height, t

    down_layer_match = re.search(r"底层\(共(\d+)层\)", floor_value)
    if down_layer_match and not is_matched:
        t = 4
        is_matched = 1
        layers = int(down_layer_match.group(1))
        total_height = layers
        return total_height, t

    count_layer_match = re.fullmatch(r"^(\d+)层$", floor_value)
    if count_layer_match and not is_matched:
        t = 5
        layers = int(count_layer_match.group(1))
        total_height = layers
        return total_height, t

    down_layer_match = re.search(r"上叠\(共(\d+)层\)", floor_value)
    if down_layer_match and not is_matched:
        t = 6
        is_matched = 1
        layers = int(down_layer_match.group(1))
        total_height = layers
        return total_height, t

    if total_height == 0:
        print(floor_value)
        raise ValueError("未能识别楼层信息")

    return total_height, 999


def main():
    df = pd.read_csv("data_without_outlier.csv", encoding='utf-8')
    df.drop(columns=['time', 'year'], inplace=True)
    df = df[df['is_deleted'] != 1]
    df.drop(columns=['is_deleted'], inplace=True)
    df.to_csv('data_first_clean.csv', index=False)

    df = pd.read_csv("data_first_clean.csv", encoding='utf-8')
    add = 0
    for index in range(len(df)):
        if '别墅' in str(df['type1'].iloc[index]):
            df.loc[index, 'type2'] = df['type1'].iloc[index]
            df.loc[index, 'type1'] = 'none'
            add += 1
    df.to_csv("data_second_clean.csv", index=False)

    df = pd.read_csv("data_second_clean.csv", encoding='utf-8')
    to_drop = []
    room = []
    hall = []
    for index in range(len(df)):
        match = re.search(r'(\d+)室(\d+)厅', df['hux'].iloc[index])
        if not match:
            to_drop.append(index)
            room.append('none')
            hall.append('none')
        else:
            room.append(match.group(1))
            hall.append(match.group(2))

    df['room'] = room
    df['hall'] = hall
    df.drop(columns=['hux'], inplace=True)
    df.drop(index=to_drop, inplace=True)
    df.to_csv("data_3th_clean.csv", index=False)

    df = pd.read_csv("data_3th_clean.csv", encoding='utf-8')
    for index in range(len(df)):
        fitment_value = df.loc[index, 'fitment']
        if '毛坯' in fitment_value or 'none' == fitment_value:
            df.loc[index, 'fitment'] = 0
        elif '精装' in fitment_value:
            df.loc[index, 'fitment'] = 2
        elif '简装' in fitment_value:
            df.loc[index, 'fitment'] = 1
        else:
            df.loc[index, 'fitment'] = 0

    df.to_csv("data_4th_clean.csv", index=False)

    df = pd.read_csv("data_4th_clean.csv", encoding='utf-8')
    for index in tqdm(range(len(df)), desc='processing', total=len(df)):
        type1_value = df.loc[index, 'type1']
        type2_value = df.loc[index, 'type2']
        if 'none' != type2_value:
            df.loc[index, 'type2'] = 1
        else:
            df.loc[index, 'type2'] = 0

        if type1_value == '平房':
            df.loc[index, 'type1'] = 0
        elif type1_value == '板楼':
            df.loc[index, 'type1'] = 1
        elif type1_value == '塔楼':
            df.loc[index, 'type1'] = 2
        elif type1_value == '板塔结合':
            df.loc[index, 'type1'] = 3
        elif type1_value == 'none':
            df.loc[index, 'type1'] = -1
        else:
            df.loc[index, 'type1'] = 0

    df.to_csv("data_5th_clean.csv", index=False)

    df = pd.read_csv("data_5th_clean.csv", encoding='utf-8')
    floor = []
    floor_type = []
    for index in tqdm(range(len(df)), total=len(df), desc="processing"):
        floor_value = df.loc[index, 'floor']
        n, ti = calculate_building_height(floor_value)
        if ti == 999:
            exit(-322)
        floor.append(n)
        floor_type.append(ti)

    df['floor_type'] = floor_type
    df['floor'] = floor
    df.to_csv('data_6th_clean.csv', index=False)

    # 定义映射字典
    towards_mapping = {
        '南': 0,
        '南 北': 1,
        '西 南': 2,
        '东南': 3,
        '北 南': 4,
        '东': 5,
        '北': 6,
        '西南': 7,
        '东 南': 8,
        '东 西': 9,
        '东南 南': 10,
        '南 西南': 11,
        '西': 12,
        '南 西': 13,
        '西北': 14,
        '南 东北': 15,
        '南 西 北': 16,
        '东南 西北': 17,
        '西南 南 北': 18,
        '北 东北': 19,
        '东北': 20,
        '西南 南': 21,
        '南 东南': 22,
        '南 北 东': 23,
        '南 东南 东 西南 西': 24,
        '西南 东南': 25,
        '东 东南': 26,
        '东 南 西': 27,
        '东 北': 28,
        '南 北 西': 29,
        '东南 西': 30,
        '西 北': 31,
        '北 东': 32,
        '东 南 北': 33,
        '西南 北': 34,
        '西南 西北': 35,
        '西南 东北': 36,
        '北 南 西': 37,
        '东南 西南': 38,
        '东南 北': 39,
        '东 西 北': 40,
        '南 东南 北': 41,
        '西北 东北': 42,
        '西 南 北': 43,
        '南 西南 北 东北': 44,
        '东 北 南': 45,
        '东 西南': 46,
        '东 东北': 47,
        '东 南 东南': 48,
        '东 西北': 49,
        '西北 南': 50,
        '东 东南 南 北': 51,
        '西 东': 52,
        '西 西北': 53,
        '南 西南 北': 54,
        '南 西北': 55,
        '南 东': 56,
        '东南 西北 东北': 57,
        '西 西南': 58,
        '西北 西': 59,
        '东南 南 西南': 60,
        '西南 西': 61,
        '东 东南 南': 62,
        '东 东南 西': 63,
        '北 东南': 64,
        '西南 西 南': 65,
        '西北 北': 66,
        '东南 南 北': 67,
        '西 北 南': 68,
        '东南 南 东': 69,
        '西北 西南': 70,
        '南 西南 西 北': 71,
        '东南 南 西 西北': 72,
        '东 南 西 北': 73,
        '东 东南 南 北 东北': 74,
        '东 东南 北': 75,
        '西南 西 北': 76,
        '西南 北 南': 77,
        '东南 北 东': 78,
        '东南 西 北': 79,
        '东 北 东北': 80,
        '北 西 南': 81,
        '北 西南': 82,
        '南 西北 北': 83,
        '南 西 西北 北': 84,
        '北 西北 西': 85,
        '东 东南 南 西南': 86,
        '东 东南 南 西南 西': 87,
        '东南 南 西南 西北 北': 88,
        '东南 东 南': 89,
        '南 北 东南 东': 90,
        '东 东南 西 北': 91,
        '东南 西南 北': 92,
        '南 东南 北 东': 93,
        '东南 西南 西北': 94,
        '东南 南 西北 北': 95,
        '西北 东南': 96,
        '东 西 南': 97,
        '南 西南 西': 98,
        '南 西南 东北': 99,
        '东南 东': 100,
        '东 南 北 西': 101,
        '东北 南': 102,
        '东北 北': 103,
        '东南 东北': 104,
        '南 东南 北 西北': 105,
        '北 西北': 106,
        '东南 南 西南 北': 107,
        '东北 西南': 108,
        '西南 西 西北': 109,
        '南 北 东北': 110,
        '西 东北': 111,
        '北 西': 112,
        '西 东 北': 113,
        '东南 南 西': 114,
        '南 西南 东南': 115,
        '南 东 东南': 116,
        '南 北 东南': 117,
        '南 东 东南 西南 西': 118,
        '北 东南 南': 119,
        '西南 西北 北': 120,
        '东 西北 南': 121,
        '东北 西北': 122,
        '南 西 东南 北': 123,
        '东 东南 东北': 124,
        '东南 南 西南 东北': 125,
        '东南 南 西北': 126,
        '西北 西南 西': 127,
        '东 南 西南': 128,
        '南 东南 西南': 129,
        '东 西 南 北': 130,
        '东 西 西北': 131,
        '东南 南 北 东北': 132,
        '西北 西南 北': 133,
        '东南 西 东': 134,
        '南 西南 西北 北': 135,
        '东 东南 西南 西': 136,
        '东南 西南 西北 东北': 137,
        '南 西南 西北': 138,
        '西 西北 北': 139,
        '东南 南 西 北': 140,
        '东南 南 西南 西': 141,
        '东 西南 东北': 142,
        '东 北 东北 南': 143,
        '东 南 东南 北': 144,
        '南 西 东': 145,
        '东北 东南': 146,
        '南 东 西': 147,
        '东 南 西南 西': 148,
        '南 东 北': 149,
        '东南 北 东北': 150,
        '东南 西南 西': 151,
        '东南 北 南': 152,
        '南 西 北 东': 153,
        '东南 南 西南 西 北': 154,
        '西 西南 南': 155,
        '东 东南 西南': 156,
        '东 西北 北': 157,
        '东北 东': 158,
        '北 南 东': 159,
        '南 北 西北': 160,
        '南 北 西南': 161,
        '东北 西南 东南 西北': 162,
        '南 北 东 西': 163,
        '东南 南 西南 西北': 164,
        '东 东南 南 西北 北': 165,
        '东南 东 南 北': 166,
        '西南 南 西': 167,
        '东 南 北 东北 东南': 168,
        '东 南 北 东北': 169,
        '南 东南 西': 170,
        '西南 东': 171,
        '南 东南 东': 172,
        '东南 西南 南': 173,
        '西 西北 北 东北': 174,
        '南 西 西南': 175,
        '东 北 西 南': 176,
        '南 北 西南 西': 177,
        '北 东 南': 178,
        '南 东北 北': 179,
        '北 东 西': 180,
        '南 西北 东南': 181,
        '西 西南 东': 182,
        '东 北 西': 183,
        '东 东南 西北': 184,
        '东 西 东南': 185,
        '东 南 西 西北': 186,
        '东 南 东南 西南': 187,
        '东南 南 西北 北 东北': 188,
        '东北 南 北': 189,
        '北 西 西北': 190,
        '东南 南 东北 北 西北': 191,
        '西北 东北 北': 192,
        '东 南 北 东南': 193,
        '东北 东 西': 194,
        '西北 东': 195,
        '西南 南 西北': 196,
        '西 东 南': 197
    }

    # 读取CSV文件
    df = pd.read_csv("data_6th_clean.csv", encoding='utf-8')

    # 填充缺失值
    df['towards'].fillna('ghjkl', inplace=True)

    # 使用映射字典替换'towards'列中的值
    df['towards'] = df['towards'].map(towards_mapping)

    # 将结果保存到新的CSV文件
    df.to_csv("end2.csv", index=False)


if __name__ == "__main__":
    main()