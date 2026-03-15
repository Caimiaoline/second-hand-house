@echo off
REM 激活虚拟环境
call conda run -n py1
cd ../../scikit_learn/new_preparation/
REM 运行第一个Python脚本
call conda run -n py1 python prepare_start.py
if %errorlevel% neq 0 (
    echo First script failed, exiting...
    exit /b %errorlevel%
)

REM 运行第二个Python脚本
call conda run -n py1 python prepare_all.py
if %errorlevel% neq 0 (
    echo Second script failed, exiting...
    exit /b %errorlevel%
)
call conda run -n py1 python prepare_end.py

echo All scripts executed successfully!
