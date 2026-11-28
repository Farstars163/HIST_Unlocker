# HIST_Unlocker

## 获取参数

1. ![1](docs/1.png)
2. ![2](docs/2.png)
3. ![3](docs/3.png)
4. ![4](docs/4.png)
5. ![5](docs/5.png)

## Python 版（探针）

脚本、依赖清单和配置都在 `python/` 目录里：

```bash
pip install -r python/requirements.txt
```

按 `python/Readme.txt` 的说明，在 `python/config.json` 中填写参数（该文件不入库，需自行创建）:

⚠️⚠️⚠️：为了保障人身安全，请不要将信息泄漏⚠️⚠️⚠️

填写 `python/config.json`：

| 字段 | 说明 |
| --- | --- |
| lockMac | 门锁蓝牙 MAC |
| aesKey | 16 字节密钥 |
| authCode | 鉴权码 |
| keyGroupId | 密钥组 ID |
| timezoneOffset | 时区偏移 |

```bash
python python/hist_unlocker.py
```

## Android 版

安装后点主界面右上角「设置」，在弹出的页面里填入 `lockMac`、`aesKey`、`authCode`、`keyGroupId`、`timezoneOffset` 并保存。参数保存在本机 SharedPreferences 中，重启 App 依然有效；保存后会用新参数自动重新连接门锁。

源码位于 `apk/`，`./gradlew assembleDebug` 构建，产物在 `apk/app/build/outputs/apk/debug/app-debug.apk`。
