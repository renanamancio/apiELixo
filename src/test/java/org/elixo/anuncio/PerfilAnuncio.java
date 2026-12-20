package org.elixo.anuncio;

import io.quarkus.test.junit.QuarkusTestProfile;

import java.util.Map;

public class PerfilAnuncio implements QuarkusTestProfile {
    @Override
    public Map<String, String> getConfigOverrides() {
        // O import.sql do projeto usa o schema elixo explicitamente.
        return Map.of(
                "quarkus.hibernate-orm.database.default-schema", "teste_anuncio",
                "quarkus.hibernate-orm.sql-load-script", "no-file");
    }
}
