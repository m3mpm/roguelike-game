package org.example.domain.gameplay;


import org.example.domain.model.entity.actor.Character;

public interface CombatService {

    boolean resolveAttack(Character attacker, Character defender, InfoService infoService);

}
