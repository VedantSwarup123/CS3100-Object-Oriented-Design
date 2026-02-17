# Reflection

Your reflection should include 1-5 sentences for each of the questions below. Answers should be answered to the best of your ability, and reference your code submission. Up to 2 points will be deducted for each question that is omitted or answered incompletely.

1. **Inheritance Design:** Why is it useful to have `MeasuredIngredient` and `VagueIngredient` both extend a common `Ingredient` class, rather than an interface? What advantages does this provide for future development? Similarly, why is the `Quantity` hierarchy beneficial?

Having Ingredient as an abstract class means I can put the shared fields (name, preparation, notes) and their getters in one place instead of copy pasting them into both MeasuredIngredient and VagueIngredient. If I used an interface I'd have to duplicate all that code. Same thing with Quantity, the unit field lives in the parent so all three quantity types just inherit it. Makes it way easier if I want to add a new ingredient or quantity type later.

2. **Composition vs Inheritance:** `MeasuredIngredient` uses composition (has-a relationship) with `Quantity`, while `ExactQuantity` uses inheritance (is-a relationship) with `Quantity`. Explain when composition is preferred over inheritance and vice versa, using examples from this assignment.

ExactQuantity extends Quantity because it genuinely IS a quantity, just a specific kind with a decimal amount. But MeasuredIngredient isn't a type of Quantity, it just HAS one. Using composition there means I can pass in any Quantity subclass and it just works. If I'd made MeasuredIngredient extend Quantity somehow I'd have a weird design and would need like ExactMeasuredIngredient, FractionalMeasuredIngredient etc which sounds awful.

3. **Immutability:** Did you make your classes immutable (i.e., their state cannot change after construction)? Why or why not? What are the tradeoffs of immutable objects in a domain model like recipes?

Yeah all my fields are private final so nothing can change after construction. For recipes this makes sense because once you say "2 cups flour" that shouldnt randomly change. The downside is if someone wants to scale a recipe they have to make new objects instead of just updating the amounts, but thats probably fine for most use cases.

4. **Type Safety:** How do the `Unit` and `UnitSystem` enums provide better type safety compared to using strings for units? Give a specific example of an error that enums prevent.

If units were strings someone could type "Cup" or "cup" or "cups" and the compiler wouldnt catch it. With the enum I have to write Unit.CUP and if I typo it the code wont even compile. Also each Unit knows its UnitSystem so I can easily check if somethings metric or imperial without doing weird string matching.

5. **Challenges:** What was the most challenging aspect of this assignment? What strategy did you use to overcome it?

The toString method in FractionalQuantity was kind of annoying because theres a lot of cases. Do you show the whole number, which abbreviation to use (singular vs plural), what if its just a fraction with no whole part. I ended up just writing a bunch of tests for different scenarios and then fixing the logic until they all passed.

6. **AI Usage:** Did you use AI to help you with this assignment? If so, how did you use it? (Note that this information will be used to help improve the course, and **not** used to penalize you for using AI, as-per our [AI policy](https://neu-pdi.github.io/cs3100-public-resources/assignments/cyb1-recipes#ai-policy-for-this-assignment).)

I only consulted AI for quick research on the java languge.
