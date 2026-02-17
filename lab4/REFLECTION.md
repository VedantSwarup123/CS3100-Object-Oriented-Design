# Lab 4 Reflection

Complete this reflection as part of your lab submission. It is **essential** that you complete this file in order to receive credit for the lab.

**Partner's Name:** Alex Chen

## Part 1 Analysis

### 1. Coupling in the Mud

What type of coupling did you identify in the "big ball of mud" implementation? (Use vocabulary from Lecture 7: control, stamp, data, common, or content coupling)

Control coupling. The NotificationType enum is passed in to control which branch of logic executes. The caller decides what happens inside the method instead of just passing data. This makes it harder to add new notification types because you have to modify the existing method every time.

### 2. Your Ratings Table

Enter your ratings table from Exercise 3.1 and explain your reasoning for one row (e.g., why you rated the approaches the way you did for "cross-cutting concerns").

| Category | Mud | Strategy (Classes) | Functional (Lambdas) |
|----------|-----|-------------------|---------------------|
| New channels | 2 | 5 | 4 |
| New filtering logic | 2 | 4 | 5 |
| Cross-cutting concerns | 1 | 5 | 3 |

**Explanation for one row:**

For cross-cutting concerns like logging, the Strategy pattern with classes is best because you can use the Decorator pattern to wrap strategies. With mud you'd have to add logging code to every if/else branch which is messy. Lambdas are harder because you can't easily wrap a lambda with another lambda in the same clean way.

### 3. Scenario Analysis

For Scenario D (the GDPR surprise), which implementation did you think handled it best? Could we have anticipated this *category* of change even without knowing the specific requirement?

Strategy pattern handles it best. You can create a GDPRNotificationDecorator that wraps any strategy and routes EU users through the compliant service. We could have anticipated this category - cross-cutting concerns that affect all notification types are pretty common (like rate limiting or compliance stuff). Even if we didn't know it would be GDPR specifically, designing for cross-cutting changes makes sense.

## Synthesis

### 4. Functional vs OO

In your own words, when should you use lambdas vs. class-based strategies? Give a concrete example of each.

Use lambdas for simple, one-off logic that doesn't need to be reused. Like if you're filtering a list of devices just once in a specific method, a lambda is cleaner. Example: `devices.stream().filter(d -> d.isAvailable()).collect(...)`.

Use class-based strategies when the logic is complex, needs to be reused in multiple places, or needs good documentation. Example: if you have a complicated SmartNotificationStrategy with multiple conditions and dependencies, making it a class with clear method names and javadocs makes it easier to understand and test.

### 5. The Production Decision

Which approach (or combination) would you choose for a production notification system? Why?

I'd use Strategy pattern with classes for the main notification types (immediate, digest, smart) because they're complex and need to be well-documented and tested. But I'd also allow lambdas for quick customizations or one-off cases during development. Like if someone needs to test a new idea quickly, they can pass in a lambda without creating a whole new class file. Once it's proven, convert it to a proper strategy class.

## Meta

### 6. Personal Takeaway

What's one thing you'll think about differently when designing code after this lab? Be specific.

I'll think more about what categories of changes are likely instead of just writing code that works now. Like instead of asking "does this work?" I'll ask "what kinds of things might change later?" Even if I can't predict the exact requirement, I can design for categories like new channels or new rules. The GDPR scenario really showed how cross-cutting concerns can come out of nowhere but you can still prepare for that category.

### 7. Disagreement and Resolution

Describe a point where you and your partner initially disagreed. What was each position? What convinced one of you to change your mind (or how did you find a middle ground)?

We disagreed on whether lambdas or classes were better for production. I thought lambdas were cleaner and less code, Alex thought classes were more maintainable. What changed my mind was when Alex pointed out that in 6 months when someone new joins the team, they can see a list of strategy classes in the IDE but lambdas are hidden in random places in the code. For a long-term production system that matters more than saving a few lines of code. We agreed that both have their place though.
