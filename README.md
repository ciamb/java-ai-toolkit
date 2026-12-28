# Java AI Toolkit

Java AI Toolkit provides reusable skills for Java development with Claude Code and Codex. Each skill provides instructions and examples for a specific task and can be adapted to the conventions of the project that uses it.

- [`create-new-api`](skills/create-new-api/SKILL.md) coordinates the creation of a REST operation that spans multiple layers.
- [`create-new-controller`](skills/create-new-controller/SKILL.md) guides the creation of a REST controller.
- [`create-new-service`](skills/create-new-service/SKILL.md) guides the creation of a service with an interface and an implementation.
- [`create-new-repository`](skills/create-new-repository/SKILL.md) guides the creation of a persistence repository with an interface and an implementation.

The skills are distributed in a Maven JAR. A project can extract them to `.claude/skills/` and `.agents/skills/` during `mvn install`.

## Install the skills in a Maven project

The JAR contains skills for Claude Code and Codex. To extract them during `mvn install`, add this plugin under `<build><plugins>` in the POM of the project where you want the directories created. If the POM already declares `maven-dependency-plugin`, add the new execution to its `<executions>`.

The example uses `1.0.0`. The JAR for that version must already be available in the local Maven repository or in a repository configured in the project.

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
                        <version>1.0.0</version>
                        <outputDirectory>${project.basedir}/.agents</outputDirectory>
                        <includes>skills/**</includes>
                        <overWrite>true</overWrite>
                    </artifactItem>
                    <artifactItem>
                        <groupId>io.github.ciamb</groupId>
                        <artifactId>java-ai-toolkit</artifactId>
                        <version>1.0.0</version>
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

The plugin retrieves the JAR using the specified coordinates. Configuring the plugin in the project's POM is sufficient.

Run `mvn install`, then check that the `SKILL.md` files are present under `.agents/skills/` and `.claude/skills/`. Each installation overwrites extracted files at the same paths.

## Multi-module projects

To extract the skills only at the project root, add the plugin under `<build><plugins>` in the root `pom.xml`. The configuration above already sets `<inherited>false</inherited>` on the extraction execution, so child modules do not inherit it. Run `mvn install` from the project root.

## Remove the skills with Maven Clean

Add this plugin under the same `<build><plugins>`. If the POM already configures `maven-clean-plugin`, merge the two `fileset` elements into its existing configuration. In a multi-module project, the example below limits this configuration to the root POM.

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

Run `mvn clean` from the same directory where you ran `mvn install`. Maven removes files that match the listed paths and preserves files at other paths, including skills you added manually. If you customize a file that matches one of these paths, `clean` also removes the customized copy. When you change the toolkit version, update the lists to match the contents of the JAR you use.

## Verify the package before release

Run `mvn clean verify` with JDK 11 or later. The JUnit tests run by Surefire check that all four skills are present and validate their frontmatter and inline Markdown links to files and headings distributed with the skills. You can also run these checks with `mvn test`. After packaging, Failsafe compares the names and contents of the files under `skills/` with those in the JAR.

These checks verify the package structure. Before releasing, also try the examples with Claude Code and Codex in a Java project.

## License

This project, including its skills and examples, is distributed under the [Apache License 2.0](LICENSE).
