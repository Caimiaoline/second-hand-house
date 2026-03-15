@echo off
REM 激活虚拟环境
call conda run -n py1
cd ../../scikit_learn/new_preparation/
call conda run -n py1 python machine_learn_test.py
echo All scripts executed successfully!