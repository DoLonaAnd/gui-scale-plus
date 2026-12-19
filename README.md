# GUI Scale Plus

ビデオ設定の「GUIの大きさ」を数値入力（例: 3.25）で自由に設定できるようにする。ウィンドウに収まる大きさまで対応。Retina搭載Mac向け。クライアント専用。

| Minecraft | バージョン | ソース |
|---|---|---|
| 1.7.10 | 1.0.0 | `1.7.10/` |
| 1.10.2 | 1.0.0 | `1.10.2/` |
| 1.12.2 | 1.0.1 | `1.12.2/` |

- modid: `guiscaleplus`
- 配布jarのファイル名は常に `guiscaleplus.jar`（Prismで同じMODとして上書きされるよう固定）。バージョンは `mcmod.info` で管理しています。
- 完成したjarは [Releases](../../releases) にあります。タグは `<Minecraftバージョン>-v<MODバージョン>`（例: `1.12.2-v1.0.1`）。

## フォルダ構成

```
<Minecraftバージョン>/
  src/main/java/       … Javaソース
  src/main/resources/  … mcmod.info・テクスチャ・モデル・言語ファイルなど
```

## ビルドについて

現在は Minecraft / Forge から作ったコンパイル用の部品を使って手元でビルドしています。これらは配布できないため、このリポジトリには含めていません。
ソースは Forge の通常のフォルダ構成（`src/main/java`・`src/main/resources`）に合わせてあるので、ForgeGradle のプロジェクトに入れてビルドすることもできます。

全MODの一覧は [dl47s-mods](https://github.com/DoLonaAnd/dl47s-mods) を見てください。

## ライセンス

MIT License
