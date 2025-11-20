package be.kdg.ip.platform_service_backend.players.domain;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

@AggregateRoot
public class Player {
    @Identity
    public PlayerId id;

    public String email;

    public String name;



}
