# RSI Spring Boot 与案例工作流

本仓库包含 Spring Boot 多模块后端，以及 Spider 2.0-Lite 3 道、BIRD 36 道、BEAVER 10 道的配置、实跑结果和逐题解释。[第四轮问题清单](cases/README.md) · [前端](https://github.com/twilight411/rsi-data-platform)

## 1. 启动 Spring Boot

准备 JDK 8、Maven 3.8.9 和课程发放的 Maven settings.xml。将凭证文件保存在仓库外，在新 PowerShell 设置 JAVA_HOME 和 RSI_MAVEN_SETTINGS 后，从仓库根目录运行。

```powershell
java -version
mvn.cmd -version
if (-not (Test-Path -LiteralPath $env:RSI_MAVEN_SETTINGS)) { throw '请设置 RSI_MAVEN_SETTINGS 为本机课程配置文件的完整路径' }
$globalMaven = Join-Path $env:TEMP "rsi-global-$PID.xml"
Set-Content -LiteralPath $globalMaven -Value '<settings xmlns="http://maven.apache.org/SETTINGS/1.0.0"/>' -Encoding utf8
mvn.cmd -gs $globalMaven -s $env:RSI_MAVEN_SETTINGS -B -ntp -Prsi-local -pl core-starter -am '-Dmaven.test.skip=true' package
if ($LASTEXITCODE -ne 0) { throw 'Maven 构建失败' }
java '-Dfile.encoding=UTF-8' -jar ./core-starter/target/core-starter-1.0.0-executable.jar --spring.profiles.active=local
```

本地模式使用 H2 内存数据库，监听 30845。看到 Started AppStarter 后，从前端首页执行「运行编排」，或访问 [Swagger API JSON](http://127.0.0.1:30845/v2/api-docs)。

## 2. 启动 Spider、BIRD 与 BEAVER 案例服务

案例服务使用 Python 3.12、sqlglot 和 mysql-connector-python。使用已获授权的本地数据，Spider 2.0-Lite 和 BIRD Dev 2024 通过只读 SQLite 访问，BEAVER 通过本地 MySQL 的 dw、neutron、nova 三个库访问。数据库、完整题库和私服认证由运行方独立准备。

```powershell
python -m pip install sqlglot==30.31.0 mysql-connector-python==26.10.0
$BirdDevDatabases = Read-Host '输入本机 BIRD Dev 的 dev_databases 目录'
$SpiderSQLite = Read-Host '输入 Spider 2.0-Lite 的本地 SQLite 目录'
python ./services/rsi-memory-agent/case_workflows.py --bird-db-root $BirdDevDatabases --spider-db-root $SpiderSQLite --mysql-port 33306
```

先将本机 MySQL 密码设为 RSI_CASE_MYSQL_PASSWORD 环境变量，或追加 --mysql-password-file 指向已有的本地凭证文件。MySQL 用户默认 root，已有只读用户时用 --mysql-user 指定。服务监听 8790，供 Next.js 的 /case-workflows 页面调用。参照 [逐题验收命令](cases/README.md) 重跑。
