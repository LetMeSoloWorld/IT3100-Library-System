package library.ui;

public class Icons {
    package library.ui;

import javafx.scene.Node;
import javafx.scene.layout.Region;
import javafx.scene.shape.SVGPath;

    /**
     * Tiện ích tạo icon vector (SVGPath) thuần JavaFX, tự đổi màu theo CSS (Light / Dark Mode).
     */
    public final class Icons {

        public static final String LIBRARY_PATH =
                "M4 10v7h3v-7H4zm6 0v7h3v-7h-3zM2 22h19v-3H2v3zm14-12v7h3v-7h-3zm-4.5-9L2 6v2h19V6l-9.5-5z";

        public static final String DASHBOARD_PATH =
                "M3 13h8V3H3v10zm0 8h8v-6H3v6zm10 0h8V11h-8v10zm0-18v6h8V3h-8z";

        public static final String DOCUMENTS_PATH =
                "M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z";

        public static final String MEMBERS_PATH =
                "M16 11c1.66 0 2.99-1.34 2.99-3S17.66 5 16 5c-1.66 0-3 1.34-3 3s1.34 3 3 3zm-8 0c1.66 0 2.99-1.34 2.99-3S9.66 5 8 5C6.34 5 5 6.34 5 8s1.34 3 3 3zm0 2c-2.33 0-7 1.17-7 3.5V19h14v-2.5c0-2.33-4.67-3.5-7-3.5zm8 0c-.29 0-.62.02-.97.05 1.16.84 1.97 1.97 1.97 3.45V19h6v-2.5c0-2.33-4.67-3.5-7-3.5z";

        public static final String LOANS_PATH =
                "M6.99 11L3 15l3.99 4v-3H14v-2H6.99v-3zM21 9l-3.99-4v3H10v2h7.01v3L21 9z";

        public static final String MOON_PATH =
                "M12 3a9 9 0 1 0 9 9c0-.46-.04-.92-.1-1.36a5.389 5.389 0 0 1-4.4 2.26 5.403 5.403 0 0 1-3.14-9.8c-.44-.06-.9-.1-1.36-.1z";

        public static final String SUN_PATH =
                "M12 7c-2.76 0-5 2.24-5 5s2.24 5 5 5 5-2.24 5-5-2.24-5-5-5zM2 13h2c.55 0 1-.45 1-1s-.45-1-1-1H2c-.55 0-1 .45-1 1s.45 1 1 1zm18 0h2c.55 0 1-.45 1-1s-.45-1-1-1h-2c-.55 0-1 .45-1 1s.45 1 1 1zM11 2v2c0 .55.45 1 1 1s1-.45 1-1V2c0-.55-.45-1-1-1s-1 .45-1 1zm0 18v2c0 .55.45 1 1 1s1-.45 1-1v-2c0-.55-.45-1-1-1s-1 .45-1 1zM5.99 4.58a.996.996 0 0 0-1.41 0 .996.996 0 0 0 0 1.41l1.06 1.06c.39.39 1.03.39 1.41 0s.39-1.03 0-1.41L5.99 4.58zm12.37 12.37a.996.996 0 0 0-1.41 0 .996.996 0 0 0 0 1.41l1.06 1.06c.39.39 1.03.39 1.41 0a.996.996 0 0 0 0-1.41l-1.06-1.06zm1.06-10.96a.996.996 0 0 0 0-1.41.996.996 0 0 0-1.41 0l-1.06 1.06c-.39.39-.39 1.03 0 1.41s1.03.39 1.41 0l1.06-1.06zM7.05 18.36a.996.996 0 0 0 0-1.41.996.996 0 0 0-1.41 0l-1.06 1.06c-.39.39-.39 1.03 0 1.41s1.03.39 1.41 0l1.06-1.06z";

        public static final String EXIT_PATH =
                "M17 7l-1.41 1.41L18.17 11H8v2h10.17l-2.58 2.58L17 17l5-5zM4 5h8V3H4c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h8v-2H4V5z";

        public static final String WARNING_PATH =
                "M1 21h22L12 2 1 21zm12-3h-2v-2h2v2zm0-4h-2v-4h2v4z";

        public static final String REFRESH_PATH =
                "M17.65 6.35A7.958 7.958 0 0 0 12 4c-4.42 0-7.99 3.58-7.99 8s3.57 8 7.99 8c3.73 0 6.84-2.55 7.73-6h-2.08A5.99 5.99 0 0 1 12 18c-3.31 0-6-2.69-6-6s2.69-6 6-6c1.66 0 3.14.69 4.22 1.78L13 11h7V4l-2.35 2.35z";

        public static final String SEARCH_PATH =
                "M15.5 14h-.79l-.28-.27A6.471 6.471 0 0 0 16 9.5 6.5 6.5 0 1 0 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z";

        private Icons() {
        }

        public static Node create(String svgPathData, double size, String... extraStyleClasses) {
            SVGPath svg = new SVGPath();
            svg.setContent(svgPathData);

            Region icon = new Region();
            icon.setShape(svg);
            icon.setScaleShape(true);
            icon.setCenterShape(true);
            icon.setPrefSize(size, size);
            icon.setMinSize(size, size);
            icon.setMaxSize(size, size);
            icon.getStyleClass().add("icon");
            if (extraStyleClasses != null && extraStyleClasses.length > 0) {
                icon.getStyleClass().addAll(extraStyleClasses);
            }
            return icon;
        }

        public static Node library(double size) {
            return create(LIBRARY_PATH, size, "icon-brand");
        }

        public static Node dashboard(double size) {
            return create(DASHBOARD_PATH, size);
        }

        public static Node documents(double size) {
            return create(DOCUMENTS_PATH, size);
        }

        public static Node members(double size) {
            return create(MEMBERS_PATH, size);
        }

        public static Node loans(double size) {
            return create(LOANS_PATH, size);
        }

        public static Node moon(double size) {
            return create(MOON_PATH, size);
        }

        public static Node sun(double size) {
            return create(SUN_PATH, size);
        }

        public static Node exit(double size) {
            return create(EXIT_PATH, size);
        }

        public static Node warning(double size) {
            return create(WARNING_PATH, size, "icon-danger");
        }

        public static Node refresh(double size) {
            return create(REFRESH_PATH, size);
        }

        public static Node search(double size) {
            return create(SEARCH_PATH, size);
        }
    }

}
