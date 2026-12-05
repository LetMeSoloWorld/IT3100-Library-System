package library.ui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.scene.control.Label;
import javafx.stage.Popup;
import javafx.stage.Window;
import javafx.util.Duration;

public class Toast {

    public static void show(Window owner, String message) {
        if (owner == null || !owner.isShowing() || message == null || message.isBlank()) return;
        // Mới chặn owner == null, chưa chặn !owner.isShowing(). Với MemberScreen thì an toàn vì chỉ gọi khi bấm nút,
        // nhưng nếu màn hình khác gọi Toast.show(...) lúc Stage chưa hiện xong sẽ lỗi vị trí hoặc crash.

        Popup popup = new Popup();
        popup.setAutoFix(true);
        popup.setAutoHide(true);

        Label label = new Label("✔ " + message);
        label.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; "
                + "-fx-padding: 10 18 10 18; -fx-background-radius: 6; "
                + "-fx-font-size: 13px; -fx-font-weight: bold; "
                + "-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.25), 8, 0, 0, 2);");

        popup.getContent().add(label);
        popup.show(owner);

        // Căn vị trí hiển thị ở góc dưới bên phải của cửa sổ chính
        popup.setX(owner.getX() + owner.getWidth() - label.getWidth() - 30);
        popup.setY(owner.getY() + owner.getHeight() - label.getHeight() - 35);

        // Giữ nguyên 2 giây rồi làm mờ dần trong 0.5 giây
        PauseTransition delay = new PauseTransition(Duration.seconds(2));
        delay.setOnFinished(e -> {
            FadeTransition fade = new FadeTransition(Duration.millis(500), label);
            fade.setFromValue(1.0);
            fade.setToValue(0.0);
            fade.setOnFinished(ev -> popup.hide());
            fade.play();
        });
        delay.play();
    }
}