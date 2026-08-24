package org.example;

import org.example.datalayer.FileGameRepository;
import org.example.datalayer.GameRepository;
import org.example.orchestration.GameplayCoordinator;
import org.example.orchestration.GameplayCoordinatorImp;
import org.example.presentation.GameLoop;
import org.example.presentation.LanternaGameView;


/**
 * Главный класс приложения, запускающий игровой цикл.
 * Поддерживает графический режим (LanternaGameView).
 *
 */
public class Main {

    public static void main(String[] args) {

        runLanternaGame();

    }

    /**
     * Запускает игру с графическим интерфейсом Lanterna.
     */
    private static void runLanternaGame() {
        try (LanternaGameView view = new LanternaGameView()) {
            view.displayStartMenu();

            GameRepository repository = new FileGameRepository();
            GameplayCoordinator coordinator = new GameplayCoordinatorImp(repository);
            GameLoop gameLoop = new GameLoop(view, coordinator);

            gameLoop.runGame();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
