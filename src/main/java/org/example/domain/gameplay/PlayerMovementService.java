package org.example.domain.gameplay;

import org.example.domain.model.Direction;
import org.example.domain.model.GameSession;

public interface PlayerMovementService {

    void handlePlayerMove(GameSession session, Direction dir);

}
