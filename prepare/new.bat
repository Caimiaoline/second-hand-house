@echo off
REM 激活虚拟环境
call conda activate py1

REM 运行第一个Python脚本
python prepare_start.py
if %errorlevel% neq 0 (
    echo First script failed, exiting...
    exit /b %errorlevel%
)

REM 运行第二个Python脚本
python prepare_all.py
if %errorlevel% neq 0 (
    echo Second script failed, exiting...
    exit /b %errorlevel%
)

echo All scripts executed successfully!
pause