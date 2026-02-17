# Lab 5: Requirements Engineering Reflection

## Partner Information

- **Your Pair Partner:** Thomas
- **Your Quad Partners:** 

---

## Part 1: Individual Interpretation

### Exercise 1.1: Your Requirements

List 5-7 specific requirements you believe the system needs.

**Requirement 1:**
> **Requirement:** Students can join a queue, see their position, and get an estimated wait time.
> **Assumption:** "Request help" means a queue system, not appointments.
> **Stakeholder:** Students know how long they'll wait; TAs get organized flow.

**Requirement 2:**
> **Requirement:** TAs can set their availability with time blocks and location, shown in a calendar with timezone support.
> **Assumption:** "Scheduled hours" means TAs set their own times; multiple campuses need timezone conversion.
> **Stakeholder:** TAs control their schedule; students see times in their timezone.

**Requirement 3:**
> **Requirement:** Students can post questions on a Q&A board that TAs answer later.
> **Assumption:** "Leaving questions for later" means an async forum, not voicemail.
> **Stakeholder:** Students get help outside live hours; TAs answer when free.

**Requirement 4:**
> **Requirement:** Virtual office hours use video calls with auto-generated meeting links.
> **Assumption:** "Virtual" means video, not just text chat.
> **Stakeholder:** Both students and TAs benefit from face-to-face for complex stuff.

**Requirement 5:**
> **Requirement:** System tracks TA workload and shows it to instructors for balancing.
> **Assumption:** "Manage workload fairly" means visibility into who's helping how many students.
> **Stakeholder:** TAs don't get overworked; instructors can rebalance.

**Requirement 6:**
> **Requirement:** Students get notified when it's their turn or when their question is answered.
> **Assumption:** "Know when to expect a response" means active notifications.
> **Stakeholder:** Students don't miss their turn.

**Requirement 7:**
> **Requirement:** Login through university SSO; students only access courses they're enrolled in.
> **Assumption:** 300 students needs proper auth to prevent abuse.
> **Stakeholder:** Security for department; privacy for students.

### Exercise 1.2: Ambiguity Identification

List 3 or more terms or phrases from the brief that you found unclear or ambiguous.

**Ambiguity 1:**
> **Phrase:** "leaving questions for later"
> **Why ambiguous:** Could be a Q&A forum, voicemail, appointment booking, or saving drafts.
> **My assumption:** Async Q&A board where TAs respond when available.

**Ambiguity 2:**
> **Phrase:** "TAs need to manage their workload fairly"
> **Why ambiguous:** "Fairly" could mean equal split, proportional to hours, self-managed, or just not overloading anyone.
> **My assumption:** System shows workload stats so instructors can rebalance.

**Ambiguity 3:**
> **Phrase:** "Students should know when they can expect a response"
> **Why ambiguous:** Could be queue wait times, TA schedules, guaranteed response times, or notifications.
> **My assumption:** Show wait times for live queue and response expectations for async.

**Ambiguity 4:**
> **Phrase:** "help with course material"
> **Why ambiguous:** Just concepts? Debugging code? Exam review? All of the above?
> **My assumption:** All course-related help - concepts, homework, debugging, exam prep.

---

## Part 2: Pair Specification

### Exercise 2.1: Interpretation Discussion Notes

Key agreements:
- We both agreed that "TA´s need to manage their workload fairly" was ambigous and it should be defined further
- We both agreed TA´s should be able to set their own availability and the system should reflect that
- We both agreed that students should be able to request help for a course via office hours

Key disagreements:
- I assumed the system to help students would be full video while my partner assumed it was text based.

Interesting assumption differences:
- TA fairness having or not having explicit caps
- Students knowing when to expect response being active notification or students checking

### Exercise 2.2: Joint Specification (8 Requirements)

1. Students shall be able to join a virtual queue for office hours, view their position, and see an estimated wait time before being helped by a TA.

2. TAs shall be able to set and modify their own availability schedule, specifying time blocks, location (in-person room or virtual), and the system shall display this in a unified calendar with time zone conversion.

3. The system shall support both text-based chat and video conferencing for virtual office hours, allowing TAs to choose their preferred mode for each session.

4. Students shall be able to post questions outside of live office hours, tagged by topic, which TAs can respond to when available.

5. The system shall display to students when TAs are available and provide estimated response times for both live queue wait and asynchronous questions.

6. The system shall track and display each TA's current workload (number of students helped) to TAs and instructors, allowing for manual rebalancing if needed.

7. All times displayed in the system shall automatically adjust to the viewer's local time zone to support students and TAs across three campuses.

8. Students shall only be able to request help for courses they are enrolled in, and the system shall authenticate users through university credentials.

**Shared Assumptions:**
- Workload fairness = visibility, not hard caps
- Virtual OH supports both text and video
- Students get response time info somehow
- System is for one course with 300 students and 10 TAs

---

## Part 3-4: The Reveal

### Exercise 3.1: Specification Comparison Notes

Observations while listening to other pair:
- They focused more on appointment scheduling instead of queues
- They didn't mention timezone support
- They had different ideas about what "virtual" meant

### Exercise 3.2: Divergence Catalog

| Topic | Pair AB's Interpretation | Pair CD's Interpretation | Impact if Built Wrong |
|-------|-------------------------|-------------------------|----------------------|
| Help format | Queue-based system | Appointment booking | Students confused about how to get help |
| Virtual OH | Video calls | Text chat only | Wrong tools built, bad user experience |
| Async questions | Q&A board | Email to TAs | Different infrastructure needed |
| Workload tracking | System shows stats | TAs self-report | No visibility vs extra work for TAs |

### Exercise 4.1: Risk Classification

| Divergence | Risk Type | Why This Classification? |
|------------|-----------|-------------------------|
| Queue vs appointments | Understanding | We interpreted the same words differently |
| Video vs text | Scope | Unclear what features are actually needed |
| Workload tracking method | Understanding | Brief didn't specify how to track |

### Exercise 4.2: What Would Have Helped?

| Divergence | Elicitation Technique | Specific Action |
|------------|----------------------|-----------------|
| Queue vs appointments | Interview | Ask how students currently get help |
| Video vs text | Observation | Watch a real office hours session |
| Workload tracking | Prototype | Show mockups to TAs and get feedback |

## Part 5: Reflection and Insights

### Exercise 5.1: User Perspective

**Which interpretation would you want as a student?**

Queue system with wait times so I know how long I'll be waiting.

**Did the "engineer" interpretation match what the "user" would want?**

Mostly, but I forgot about mobile access which would be nice.

**Requirements neither pair thought of that you'd want as a user:**

- Mobile app
- Question history
- Anonymous questions

### Exercise 5.2: Questions for the Client

1. Queue or appointments - how do students currently get help?
2. Video or text for virtual OH?
3. How fast should async questions be answered?

---

## Meta Reflection

### 1. Most Surprising Divergence

The queue vs appointment thing. Seemed obvious to me but the other pair saw it totally differently.

### 2. Engineer vs. User

I focused on backend stuff but as a user I just want it to be fast and easy.

### 3. Future Behavior

Ask more questions before assuming stuff.
