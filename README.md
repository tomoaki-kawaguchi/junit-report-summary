# junit-report-summary

JUnit / Maven Surefire が出力するテスト結果XML（`TEST-*.xml`）を読み込み、
件数・成功率・失敗一覧・遅いテストを1画面にまとめて表示するコマンドラインツールです。

テストの件数が増えると、XMLを1つずつ開いて結果を確認するのは大変です。
QAとしてテスト結果を確認してきた経験から、「全体の状況と、見るべき失敗をすぐ把握できる」ことを目的に作りました。

## 実行例

```
$ java -jar target/junit-report-summary.jar target/surefire-reports
Tests: 3   Passed: 1   Failed: 1  Errors: 1  Skipped: 0
Pass rate: 33.3%   Time: 0.30s

Failed tests:
  - CalculatorTest#divide : expected 2 but was 3
  - CalculatorTest#divideByZero : / by zero

Slowest tests:
  - CalculatorTest#add : 0.10s
  - CalculatorTest#divide : 0.10s
  - CalculatorTest#divideByZero : 0.10s
```

## 主な機能

- フォルダ内の `TEST-*.xml` をすべて読み込み、件数を合計
- 成功率と合計実行時間を表示
- 失敗・エラーになったテストを、クラス名・テスト名・メッセージ付きで一覧表示
- 実行時間の長いテストを上位5件まで表示
- 結果を終了コードで返すため、CI（GitHub Actions など）で利用可能

## 終了コード

| 状況 | 表示 | 終了コード |
|---|---|---|
| すべて成功 | 集計結果 | 0 |
| 失敗・エラーあり | 集計結果と失敗一覧 | 1 |
| フォルダが存在しない | `Error: directory not found: ...` | 2 |
| テスト結果XMLが1件もない | `Error: no test results found in: ...` | 2 |
| XMLが壊れている | `Error: Invalid XML file: ...` | 2 |

「テストの失敗（1）」と「ツールへの入力の問題（2）」を区別しています。

## 動作環境

- Java 17 以上
- Maven 3.9 以上（ビルドする場合）

## 使い方

```
# ビルド（テストを実行してから jar を作成）
mvn package

# 実行
java -jar target/junit-report-summary.jar <テスト結果XMLのフォルダ>
```

## テスト

```
mvn test
```

JUnit 5 で13件のテストを用意しています。
正常系に加えて、壊れたXMLなどの異常系もテストしています。
テスト用のXMLは `src/test/resources` にあります。

## 構成

| クラス | 役割 |
|---|---|
| `Main` | 引数のチェック、結果の表示、終了コードの決定 |
| `ReportParser` | XMLの読み込みと集計（標準ライブラリのDOMパーサーを使用） |
| `TestSummary` | 件数・成功率などの集計結果（record） |
| `FailedTest` | 失敗したテスト1件の情報（record） |
| `TestCaseTime` | テスト1件の実行時間（record） |

## 今後の予定

- Markdown形式での出力（GitHub Actions の結果画面への表示用）
- GitHub Actions によるビルドとテストの自動実行