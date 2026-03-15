import pandas as pd
from ast import literal_eval

df = pd.read_csv("process_time_other.csv")

position = df['position']
new_position = []
for ps in position:
    ps = literal_eval(ps)
    ps = [o.strip() for o in ps]
    ps = '-'.join(ps)
    new_position.append(ps)

df['position'] = new_position
df.to_csv("process_time_other_position.csv",index=False)
