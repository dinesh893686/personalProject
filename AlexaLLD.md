                   ┌────────────────────────────┐
                   │    AlexaDevice (Singleton)
                   │  - deviceId, userId
                   │  - wakeWordDetector
                   │  - audioInputProcessor
                   │  - skillExecutor (Strategy)
                   │  - responseGenerator (Strategy)
                   │-----------------------------------------
                   │  + getInstance()
                   │  + processVoiceCommand(audio)
                   │  + executeSkill(intent)
                   │  + generateResponse(result)
                   └────────────────────────────┘
                                   │
                                   │ uses
                                   ▼
      ┌───────────────────────────────────────────┐
      │            WakeWordDetector               │
      │ - wakeWords: Set<String>                  │
      │ - detectionThreshold                      │
      │-------------------------------------------│
      │ + detect(audioStream)                     │
      │ + registerWakeWord(word)                  │
      └───────────────────────────────────────────┘
                                   │
                                   │ processes
                                   ▼
     ┌─────────────────────────────────────────────────────┐
     │              AudioInputProcessor                    │
     │ - audioStream: AudioStream                         │
     │ - sampleRate, channels                              │
     │-----------------------------------------------------│
     │ + capture()  (thread-safe, blocking)               │
     │ + convertToText()                                  │
     └─────────────────────────────────────────────────────┘


         Skill (abstract) ───────────────┐
     ┌───────────────────────┐             │ Factory Pattern
     │ - skillName, version   │◄────────────┘
     │ + execute(intent)       │
     │ + canHandle(intent)     │
     └───────────────────────┘
           ▲         ▲         ▲
   MusicSkill   WeatherSkill   SmartHomeSkill
   extends      extends        extends
   Skill        Skill          Skill


                 IntentHandler (Strategy)
        ┌────────────────────────────────────────────┐
        │ + handle(intent, context)                 │
        └────────────────────────────────────────────┘
           ▲                           ▲
           │                           │
     MusicIntentHandler       WeatherIntentHandler
     (default, configurable)   (open for extension)


                  ResponseGenerator (Strategy)
        ┌────────────────────────────────────────────┐
        │ + generate(responseData, format)           │
        └────────────────────────────────────────────┘
           ▲             ▲                ▲
           │             │                │
   TextResponse    AudioResponse    VisualResponse
   Generator       Generator        Generator


                  ┌────────────────────────────────┐
                  │         Intent                 │
                  │ - intentName                   │
                  │ - slots: Map<String, Object>   │
                  │ - confidence                   │
                  │ - userId                       │
                  │--------------------------------│
                  │ immutable object               │
                  └────────────────────────────────┘


                  CommandProcessor (Command Pattern)
        ┌────────────────────────────────────────────┐
        │ + execute(command)                        │
        │ + undo()                                   │
        └────────────────────────────────────────────┘
           ▲             ▲                ▲
           │             │                │
   PlayMusicCommand   SetAlarmCommand   ControlDeviceCommand


     Observer Pattern (for events like SKILL_ACTIVATED/RESPONSE_READY)
     ┌──────────────────────┐
     │ AlexaEventSubject    │----> Multiple Observers
     │ + register(observer) │       (Logger, Analytics, Notifier)
     │ + notify(event)      │
     └──────────────────────┘


     Chain of Responsibility (Intent Routing)
     ┌──────────────────────┐
     │ IntentRouter         │
     │ + setNext(handler)   │
     │ + route(intent)      │
     └──────────────────────┘
           │
           ▼
     ┌──────────────────────┐
     │ MusicIntentHandler   │───┐
     └──────────────────────┘   │
           │                     │
           ▼                     │
     ┌──────────────────────┐   │
     │ WeatherIntentHandler  │───┤
     └──────────────────────┘   │
           │                     │
           ▼                     │
     ┌──────────────────────┐   │
     │ SmartHomeHandler      │───┤
     └──────────────────────┘   │
           │                     │
           ▼                     │
     ┌──────────────────────┐   │
     │ DefaultHandler       │◄──┘
     └──────────────────────┘


Must-Say Design Talking Points (Super Short)
✅ Design Patterns Used


Singleton → AlexaDevice (only one instance per device)


Factory Pattern → SkillFactory creates MusicSkill/WeatherSkill/SmartHomeSkill


Strategy Pattern → Intent handling, Response generation


Command Pattern → Skill execution (undoable operations)


Observer Pattern → Notify analytics/logging when skill activated


Chain of Responsibility → Intent routing through handlers


Adapter Pattern → Integrate with external services (Spotify, WeatherAPI)


Decorator (optional) → Add-ons to responses (proactive suggestions, follow-ups)



✅ Thread Safety


AudioInputProcessor has synchronized capture() & blocking queue


Intent object is immutable


Skill execution uses thread pool (ExecutorService)


WakeWordDetector uses atomic flags for detection state


Response generation uses ConcurrentHashMap for caching



✅ OOD Principles


SRP → Each class has single responsibility
(AudioInputProcessor handles audio, IntentHandler handles intents)


OCP → Add new skill type or intent handler without modifying existing code (plug new Strategy)


LSP → MusicSkill/WeatherSkill extend Skill correctly


ISP → Separate interfaces: IntentHandler, ResponseGenerator, Skill


DIP → AlexaDevice depends on abstractions (Skill interface, Strategy interfaces)



✅ Extensibility


Add new Skill (e.g., ShoppingSkill) → extend Skill + update Factory


Add new Intent Handler → new Strategy implementation


Add new Response Format → new ResponseGenerator


Add new Wake Word → register with WakeWordDetector


Add new Command → implement Command interface



✅ Key Components Explained


WakeWordDetector → Continuously listens for "Alexa" wake word


AudioInputProcessor → Captures and converts speech to text


IntentHandler → Understands user intent from text (NLP/NLU)


SkillExecutor → Executes the appropriate skill based on intent


ResponseGenerator → Converts skill result to audio/text response


CommandProcessor → Handles undoable operations (Command pattern)


EventSubject → Notifies observers about system events



🏁 One-Sentence System Flow
User says "Alexa" → WakeWordDetector activates → AudioInputProcessor captures speech → NLP converts to Intent → Chain of Responsibility routes to IntentHandler → SkillFactory creates Skill → SkillExecutor executes → ResponseGenerator creates response → Audio output to user → Observers notified.

If you want, I can also give you a clean class diagram UML image or a 2-min verbal pitch for the interviewer.

