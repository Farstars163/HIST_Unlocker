# HIST_Unlocker

## 获取相关参数，以下操作均为 [Charles](https://www.charlesproxy.com/)程序内，需自行下载安装

1.双击运行Charles按图片步骤操作即可 ![1](docs/1.png)
2. ![2](docs/2.png)
3. ![3](docs/3.png)
4. ![4](docs/4.png)
5. ![5](docs/5.png)

## Python 版（探针）

脚本、依赖清单和配置都在 `python/` 目录里：

```bash
pip install -r python/requirements.txt
```

按 `python/README.txt` 的说明，在 `python/config.json` 中填写参数）:

⚠️⚠️⚠️：请勿让他人替你操作，请不要将信息泄漏⚠️⚠️⚠️

填写 `python/config.json`：

| 字段 | 说明 |
| --- | --- |
| lockMac | 门锁蓝牙 MAC，12 位十六进制，可带可不带冒号（如 `a1b2c3d4e5f6`） |
| aesKey | 16 字节密钥 |
| authCode | 鉴权码 |
| keyGroupId | 密钥组 ID |
| timezoneOffset | 时区偏移 |

```bash
python python/hist_unlocker.py
```

## Android 版

安装后点主界面右上角「设置」，在弹出的页面里填入 `lockMac`、`aesKey`、`authCode`、`keyGroupId`、`timezoneOffset` 并保存。

源码位于 `apk/`，`./gradlew assembleDebug` 构建。
