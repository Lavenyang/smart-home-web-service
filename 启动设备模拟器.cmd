@echo off
setlocal
cd /d "%~dp0"
where py >nul 2>nul
if errorlevel 1 goto python
py -3 scripts\device_simulator.py
goto done
:python
python scripts\device_simulator.py
:done
pause