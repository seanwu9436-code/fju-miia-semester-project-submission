# ngrok + LINE bot 操作方法

## 操作步驟

1. 先註冊 [ngrok](https://ngrok.com/download/linux)，這邊使用 GitHub 帳號快速登入

2. 下載檔案後解壓縮，打開 ngrok

3. 輸入指令

    ```bash
    ngrok http 8080
    ```

    ![ngrok啟動畫面](line_setup/image.png)

    > [!NOTE]
    > forwarding 前面的網址複製起來

4. 打開LINE Official Account Manager，登入自己的line帳號

5. 建立新的帳號，名字為"慢性病篩檢自助平台官方帳號"

6. 打開右上角設定>回應設定，開啟Webhook，關閉自動回應訊息

7. 到 Messaging API，把剛剛在 ngrok 複製的網址貼到 Webhook URL，後面加上 `/callback`。記下上方的 Channel secret （開一個記事本記下，不要只有複製）

    ![Channel secret位置](line_setup/image-5.png)

8. 打開 LINE Developers，一樣登入後到 Messaging API，記下 Channel access token，跟剛剛的 Channel secret 一起貼到記事本

    ![Channel access token位置](line_setup/image-6.png)

9. 打開 spring initializr，建立一個新的專案，並且加入以下的 Dependencies

    ![Spring Boot Dependencies](line_setup/image-1.png)

10. 打開 `pom` 檔，加入以下內容

    ```xml
    <!-- line bot -->
    <dependency>
        <groupId>com.linecorp.bot</groupId>
        <artifactId>line-bot-spring-boot</artifactId>
        <version>5.0.3</version>
    </dependency>
    ```

11. 打開 `src/main/resources/application.properties`，把剛剛記事本貼的 Channel access token 和 Channel secret 填上去

    ![Channel access token和Channel secret填入位置](line_setup/image-2.png)

12. 在 demo 中建立 `LinebotHandler.java`，加入以下內容

    ```java
    import com.linecorp.bot.model.event.Event;
    import com.linecorp.bot.model.event.MessageEvent;
    import com.linecorp.bot.model.event.message.TextMessageContent;
    import com.linecorp.bot.model.message.Message;
    import com.linecorp.bot.model.message.TextMessage;
    import com.linecorp.bot.spring.boot.annotation.EventMapping;
    import com.linecorp.bot.spring.boot.annotation.LineMessageHandler;
    import org.slf4j.Logger;
    import org.slf4j.LoggerFactory;

    @LineMessageHandler
    public class LinebotHandler {

        private final Logger log = LoggerFactory.getLogger(LinebotHandler.class);

        @EventMapping
        public Message handleTextMessageEvent(MessageEvent<TextMessageContent> event) {
            log.info("event: " + event);
            final String originalMessageText = event.getMessage().getText();
            return new TextMessage(originalMessageText);
        }

        @EventMapping
        public void handleDefaultMessageEvent(Event event) {
            System.out.println("event: " + event);
        }
    }
    ```

13. 回到 Command Prompt，輸入以下指令

    ```bash
    mvnw spring-boot:run
    ```

14. 回到 LINE Developers，在 Webhook URL 按下 Verify 後會彈出成功視窗，這代表 API 有成功連線

    ![Webhook URL Verify成功](line_setup/image-3.png)

15. 回到LINE官方帳號，可以隨意輸入文字，看到以下畫面就代表成功了

    ![LINE 成功畫面](line_setup/image-4.png)

## 版本相容性

> [!WARNING]
> 版本相容性：在測試過程中發現，若使用本教學的設定方式，搭配 Spring Boot 2.7.5 可以順利啟動並成功接收 LINE Webhook
>
> 但本專案原本使用 Spring Boot 3.x，因此不建議直接將整個專案降版至 2.7.5，否則可能影響既有功能

建議做法

- 若要快速測試 LINE Bot，可使用 Spring Boot 2.7.5 建立獨立測試專案
- 若需整合進現有專案（Spring Boot 3.x），應確認 LINE Bot SDK 與 Jakarta EE 相容，並調整相關設定
