# AGENT Instructions

## Project

`java-ai-toolkit` is a library of agent skills for Java development, used with Claude Code and Codex. It is packaged as a Maven JAR and unpacked into consumer projects. Your job here is to help the author write and improve these skills.

## How to work with the author

- Reply in Italian. Write skill files in English.
- Guide first: ask questions, propose, and review. Create or edit files only when the author asks.
- Never invent the author's coding conventions. Derive them from real examples or ask, one question at a time.
- When something in a draft is weak or contradictory, say so and explain why.

## Layout

- `skills/<name>/SKILL.md`: the instructions.
- `skills/<name>/examples/`: code samples written by the author.

This is the only source. Copies under `.claude/` or `.agents/` in other projects are generated.

## Workflow for a new skill

1. Agree on the goal, when the skill applies, and what is out of scope.
2. Collect at least two real examples from the author.
3. Draft `SKILL.md`.
4. Propose three test requests: a normal case, an ambiguous one, and an out-of-scope one.
5. After the author runs them, turn each difference from the expected code into a general rule, not a fix for that single case.

## Rules for skills

- Frontmatter contains only `name` (same as the folder name) and `description` (what it does, when to use it, when not to).
- One skill, one responsibility.
- Stay portable: no product-specific tools, commands, models or subagent features.
- Use relative paths, and check that every linked file and heading exists.
- State the scope, what to do when information is missing, the precedence (request, then target project, then skill), how to verify the result, and the delivery summary.
- The delivery summary must give the next skill what it needs, such as class names and method signatures.
- Keep `SKILL.md` short. Move long code into `examples/`.
- Remove company data, credentials and internal names from examples.

## Before calling a skill done

- It does not overlap or conflict with another skill in `skills/`.
- `mvn clean package` succeeds and the JAR contains the skill.
- The author has tested it with both Claude Code and Codex.
 
