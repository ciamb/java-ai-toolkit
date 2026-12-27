# Java AI Toolkit

Java AI Toolkit raccoglie skill riutilizzabili per lo sviluppo Java con Claude Code e Codex. Ogni skill fornisce istruzioni ed esempi per un compito specifico, da adattare alle convenzioni del progetto in cui viene usata.

- [`create-new-api`](skills/create-new-api/SKILL.md) coordina la creazione di un'operazione REST che coinvolge più livelli.
- [`create-new-controller`](skills/create-new-controller/SKILL.md) guida la creazione di un controller REST.
- [`create-new-service`](skills/create-new-service/SKILL.md) guida la creazione di un servizio con interfaccia e implementazione.
- [`create-new-repository`](skills/create-new-repository/SKILL.md) guida la creazione di un repository di persistenza con interfaccia e implementazione.

Le skill sono distribuite in un JAR Maven. Il progetto che le usa può estrarle durante `mvn install` nelle cartelle `.claude/skills/` e `.agents/skills/`.

## Verificare il pacchetto prima della release

Esegui `mvn clean verify` con JDK 11 o successivo. I test JUnit eseguiti da Surefire controllano la presenza delle quattro skill, il frontmatter e i collegamenti Markdown in linea verso file e intestazioni distribuiti con le skill. Puoi eseguire questi controlli anche con `mvn test`. Dopo il packaging, Failsafe confronta nomi e contenuti dei file sotto `skills/` con quelli nel JAR.

La verifica è strutturale. Prima della release prova anche gli esempi con Claude Code e Codex in un progetto Java.

## Installare le skill in un progetto Maven

Il JAR contiene le skill per Claude Code e Codex. Per estrarle durante `mvn install`, aggiungi questo plugin in `<build><plugins>` nel POM del progetto in cui vuoi creare le cartelle. Se il POM dichiara già `maven-dependency-plugin`, aggiungi la nuova esecuzione alle sue `<executions>`.

L'esempio usa `1.0.0-SNAPSHOT`. Il JAR di quella versione deve essere già disponibile nel repository Maven locale o in un repository configurato nel progetto.

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-dependency-plugin</artifactId>
    <version>3.8.1</version>
    <executions>
        <execution>
            <id>install-java-ai-toolkit-skills</id>
            <inherited>false</inherited>
            <phase>install</phase>
            <goals>
                <goal>unpack</goal>
            </goals>
            <configuration>
                <artifactItems>
                    <artifactItem>
                        <groupId>io.github.ciamb</groupId>
                        <artifactId>java-ai-toolkit</artifactId>
                        <version>1.0.0-SNAPSHOT</version>
                        <outputDirectory>${project.basedir}/.agents</outputDirectory>
                        <includes>skills/**</includes>
                        <overWrite>true</overWrite>
                    </artifactItem>
                    <artifactItem>
                        <groupId>io.github.ciamb</groupId>
                        <artifactId>java-ai-toolkit</artifactId>
                        <version>1.0.0-SNAPSHOT</version>
                        <outputDirectory>${project.basedir}/.claude</outputDirectory>
                        <includes>skills/**</includes>
                        <overWrite>true</overWrite>
                    </artifactItem>
                </artifactItems>
            </configuration>
        </execution>
    </executions>
</plugin>
```

Il plugin recupera il JAR tramite le coordinate indicate. È sufficiente configurare il plugin nel POM del progetto.

Esegui `mvn install`, poi verifica che i file `SKILL.md` siano presenti sotto `.agents/skills/` e `.claude/skills/`. Ogni installazione sovrascrive i file estratti con lo stesso percorso.

## Progetti multi-modulo

Per estrarre le skill solo nella root, aggiungi il plugin al `pom.xml` della root sotto `<build><plugins>`. Il blocco qui sopra contiene già `<inherited>false</inherited>` nell'esecuzione di estrazione, quindi i moduli figli non la ereditano. Esegui `mvn install` dalla root.

## Rimuovere le skill con Maven Clean

Aggiungi questo plugin nello stesso `<build><plugins>`. Se hai già configurato `maven-clean-plugin` nel POM, integra i due `fileset` nella configurazione esistente. In un progetto multi-modulo, il blocco qui sotto limita questa configurazione al POM della root.

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-clean-plugin</artifactId>
    <version>3.4.1</version>
    <inherited>false</inherited>
    <configuration>
        <filesets>
            <fileset>
                <directory>${project.basedir}/.agents/skills</directory>
                <followSymlinks>false</followSymlinks>
                <includes>
                    <include>create-new-api/**</include>
                    <include>create-new-controller/**</include>
                    <include>create-new-repository/**</include>
                    <include>create-new-service/**</include>
                </includes>
            </fileset>
            <fileset>
                <directory>${project.basedir}/.claude/skills</directory>
                <followSymlinks>false</followSymlinks>
                <includes>
                    <include>create-new-api/**</include>
                    <include>create-new-controller/**</include>
                    <include>create-new-repository/**</include>
                    <include>create-new-service/**</include>
                </includes>
            </fileset>
        </filesets>
    </configuration>
</plugin>
```

Esegui `mvn clean` dalla stessa directory da cui hai eseguito `mvn install`. Maven rimuove i file elencati e conserva i file con percorsi diversi, comprese le skill aggiunte a mano. Se personalizzi un file elencato, `clean` rimuove anche quella copia. Quando cambi versione del toolkit, aggiorna gli elenchi in base ai file contenuti nel JAR che usi.

## Licenza

Il progetto, incluse le skill e i relativi esempi, è distribuito con licenza [Apache 2.0](LICENSE).
