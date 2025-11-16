# 闹钟应用

一个功能完整的Android闹钟应用，使用AnyDialog库实现对话框功能。

## 功能特点

1. **设置闹钟**
   - 选择时间（小时和分钟）
   - 设置闹钟标签
   - 自动保存到本地数据库

2. **查看和修改闹钟**
   - 点击闹钟条目可编辑
   - 实时更新时间和标签
   - 开关控制闹钟启用状态

3. **删除闹钟**
   - 点击删除图标
   - 使用AnyDialog库弹出确认对话框
   - 确认后删除闹钟

## 技术实现

- **数据库**：SQLite数据库存储闹钟数据
- **界面**：RecyclerView展示闹钟列表
- **对话框**：AnyDialog库实现各种对话框
- **构建工具**：Gradle，使用阿里云镜像加速编译

## 使用方法

1. 点击右下角的加号按钮添加新闹钟
2. 在时间选择对话框中设置时间和标签
3. 点击保存按钮保存闹钟
4. 点击已保存的闹钟条目可编辑
5. 使用开关控制闹钟的启用状态
6. 点击删除图标删除闹钟

## 编译说明

项目已配置阿里云镜像地址，编译时会自动使用国内镜像源加速下载依赖。

编译命令：
```
.\gradlew assembleDebug
```

## 项目结构

```
app/
├── src/
│   ├── main/
│   │   ├── java/pers/goweii/anydialog/
│   │   │   ├── Alarm.kt          # 闹钟数据模型
│   │   │   ├── AlarmDatabaseHelper.kt  # 数据库帮助类
│   │   │   ├── AlarmDao.kt       # 数据库操作类
│   │   │   ├── AlarmAdapter.kt   # RecyclerView适配器
│   │   │   └── MainActivity.kt   # 主界面
│   │   └── res/
│   │       ├── layout/
│   │       │   ├── activity_main.xml      # 主界面布局
│   │       │   ├── item_alarm.xml         # 闹钟列表项布局
│   │       │   ├── dialog_alarm_set.xml   # 闹钟设置对话框
│   │       │   └── dialog_confirm_delete.xml  # 删除确认对话框
│   │       └── ...
│   └── ...
└── ...
```
