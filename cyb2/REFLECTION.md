# Reflection

Your reflection should include 1-5 sentences for each of the questions below. Answers should be answered to the best of your ability, and reference your code submission. Up to 2 points will be deducted for each question that is omitted or answered incompletely.

## 1. API Design & Coupling

Why are transformation methods on `Recipe` rather than in a separate service? What type of coupling exists between `Recipe` and `ConversionRegistry`, and how does the design keep it loose?

I put transformation methods on Recipe because it already has all the info about ingredients and instructions so it made sense there. Recipe only depends on the ConversionRegistry interface, not LayeredConversionRegistry directly, so if we wanted to use a different implementation later we could just swap it out without touching Recipe.

## 2. Responsibility Assignment

Where did you put the logic for transforming ingredients? Did you add helper methods to domain classes? How did you decide what belongs where?

Most of the transformation stuff is in Recipe using private helpers like scaleIngredients() and convertIngredients(). I broke it into smaller methods so scale(), convert() etc aren't huge. The actual math for converting units is in ConversionRule and finding which rule to use is the registry's job. Basically tried to keep things where they make sense - Recipe deals with recipe stuff, registry deals with conversion rules.

## 3. Information Hiding

What design decisions are hidden behind the `ConversionRegistry` interface? What could change in `LayeredConversionRegistry` without affecting code that uses the interface?

The interface doesn't expose how rules are stored internally or how it picks which rule to use. LayeredConversionRegistry could switch from using Lists to something else or cache common conversions and Recipe wouldn't know or care. As long as convert() gives back the right answer everything still works.

## 4. Immutability

What are the benefits and costs of requiring immutable `Recipe` objects? How did immutability affect your transformation implementation?

The good part is you don't get bugs where something modifies a recipe unexpectedly. The annoying part is you have to make new objects constantly instead of just changing a field. So all my transformation methods create a whole new Recipe with new lists and everything. More code but less confusing to debug.

## 5. Extensibility

Pick one future requirement (e.g., bulk conversion to metric, export with unit preferences, a `RecipeBook` class). How well does your design support it? What would need to change?

For metric conversion you could just loop through recipes and call convert() on each one. The registry can already handle custom density rules so you'd just load it up with metric conversions. One thing that might be annoying is if you want to convert to grams AND milliliters at the same time since convert() only takes one target unit.

## 6. AI Usage (Ungraded)

Did you use AI assistance? If so, describe how and reflect on whether it helped or hindered your learning of design principles.

I consulted Ai to help me understand some of the errors I was getting from the compilier. I dont think it affected my learning of the design principles, but it did help me understand some of the more nuanced aspects of the code.
