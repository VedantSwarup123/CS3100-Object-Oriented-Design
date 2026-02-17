# Reflection

Complete all 6 questions below. Each question is worth **4 points** (24 points total).

Your reflection should include **3-5 sentences** for each question. Reference your code submission
with specific file names, class names, or method names where appropriate.

---

## Q1: Domain Model Design (4 points)

**Prompt:** Describe your approach to implementing `PersonalCollectionImpl` and `WebCollectionImpl`.
How did you leverage the `CookbookImpl` reference implementation? What modifications did you make
for each collection type's unique metadata?

**Your Answer:**

I basically just followed `CookbookImpl`'s layout for both classes, keeping the same private `@JsonCreator` constructor, `List.copyOf()` calls, and builder setup. For `PersonalCollectionImpl` I needed to add `description` and `notes` fields, both nullable, and I reused the `isBlank()` trick from `CookbookImpl` to turn whitespace-only strings into null so the getters give back `Optional.empty()`. `WebCollectionImpl` was a bit different since `sourceUrl` is required, so I added a null check for it in `build()`. I also added optional `dateAccessed` and `siteName` fields there. Both classes make new instances in `addRecipe()` and `removeRecipe()` instead of mutating anything.

---

## Q2: Architecture and Testability (4 points)

**Prompt:** The assignment uses interfaces (`RecipeCollection`, `RecipeRepository`) with concrete
implementations. Give a specific example from your code showing how this separation enables testing.
What would be harder to test without the interface abstraction?

**Your Answer:**

In `JsonRecipeCollectionRepositoryTest` I typed the field as `RecipeCollectionRepository` (the interface) but the actual object is a `JsonRecipeCollectionRepository` pointing at a `@TempDir`. Since the tests only use interface methods like `save()` and `findById()`, you could swap in a totally different implementation and the tests would still work. If there was no interface and everything just called `JsonRecipeCollectionRepository` directly, then anything that touches persistence (like `UserLibrary`) would need real files to test, which would be annoying and slow.

---

## Q3: JSON Serialization (4 points)

**Prompt:** Explain how polymorphic serialization works for `RecipeCollection` in your
`JsonRecipeCollectionRepository`. What Jackson annotations did you add and why? Show an example of
the JSON structure for one collection type.

**Your Answer:**

I put `@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "type")` on `RecipeCollection` so Jackson adds a `"type"` field to the JSON output. Then `@JsonSubTypes` tells it that `"cookbook"` means `CookbookImpl`, `"personal"` means `PersonalCollectionImpl`, etc. Each impl class has `@JsonCreator` on its constructor with `@JsonProperty` on each param so Jackson knows how to rebuild the object. I had to set `FAIL_ON_UNKNOWN_PROPERTIES = false` because `getSourceType()` creates a `"sourceType"` field in the JSON that doesn't match any constructor parameter. For example a personal collection looks like: `{"type": "personal", "id": "pc-1", "title": "Family Recipes", "recipes": [], "description": "Grandma's collection", "notes": null, "sourceType": "PERSONAL"}`.

---

## Q4: AI Effectiveness (4 points)

**Prompt:** Identify two specific tasks where AI assistance was most valuable and one where it was
least helpful. For each, explain why you think the AI performed that way.

**Your Answer:**

Copilot was really good at generating `PersonalCollectionImpl` and `WebCollectionImpl` since it was mostly copying the `CookbookImpl` pattern and swapping fields around. It was also helpful for writing tests in `RecipeCollectionTest` and `JsonRecipeCollectionRepositoryTest` because it came up with edge cases I might not have thought of, like testing blank-string normalization and checking that types survive a save/load round trip. Where it struggled was `MarkdownExporter` formatting. It kept getting the newlines wrong around the `---` separators and I had to go back and read the test assertions myself to figure out the exact expected format.

---

## Q5: AI for Understanding Code (4 points)

**Prompt:** This assignment provided substantial starter code (interfaces, Jackson-annotated
classes, design patterns). Describe how you used AI to understand unfamiliar parts of the provided
code. What specific questions did you ask? What did you learn that you wouldn't have figured out as
quickly on your own?

**Your Answer:**

I opened the `RecipeCollection` interface and `CookbookImpl` side by side and used Copilot Chat in Ask mode to explain how `@JsonTypeInfo` and `@JsonSubTypes` work. It told me Jackson looks at the `"type"` field in the JSON to figure out which class to create, which honestly I would not have gotten from just reading the annotations. I also asked why the constructor is private with `@JsonCreator` when there's a public builder. Turns out Jackson calls the constructor directly during deserialization, bypassing the builder entirely. That also helped me understand why `List.copyOf()` is in the constructor, since that's the real entry point for data coming in from JSON.

---

## Q6: AI Iteration (4 points)

**Prompt:** Describe a specific instance where AI-generated code didn't work correctly on the first
try. What was the original code? What was wrong with it? How did you fix it (with or without AI
help)?

**Your Answer:**

The first version of `exportCollection()` that Copilot generated always appended `---` and the footer at the end, even when the recipe list was empty. But the tests expect empty collections to just have the title and maybe metadata, no separators or footer. On top of that it was using `---\n` between sections with no blank lines around it, when the tests wanted `\n---\n\n` with blank lines on both sides. I wrapped the whole separator/footer section in `if (!recipes.isEmpty())` and changed the separator string to have the right newlines. Took me a few tries running the tests to get it exactly right.

---
