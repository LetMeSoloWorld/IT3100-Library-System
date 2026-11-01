package library;

import javafx.application.Application;
import library.repository.InMemoryRepository;
import library.service.LibraryService;
import library.ui.DocumentScreen;


public class FxDemoMain {
    public static void main(String[] args) {
        LibraryService service = new LibraryService(new InMemoryRepository());
        DocumentScreen.setSharedService(service);
        Application.launch(DocumentScreen.class, args);
    }
}
