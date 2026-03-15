import pandas as pd

df = pd.read_csv('process_time_other_position.csv')

position = set()
for index, ps in enumerate(df['position']):
    position.add(ps)

with open('position.txt', 'w', encoding='utf-8') as f:
    f.write(str(position))