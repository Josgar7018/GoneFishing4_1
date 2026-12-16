GONE FISHIN' 4.1
================
THE GOAL: BECOME THE ULTIMATE SPEARO
----------------------------------------------------------------------------
Unlock all 14 achievements: catch every kind of legal fish, own every piece of gear,
dive every site, and more (see the Logbook on the map). Your career saves after every
trip and every purchase.

You start with $100 and a pole spear. Everything else is locked until you can afford it.
First stop: the Dive Shop for a fishing license. The shop worker quizzes you before he
sells any license ("Do you even know what you're hunting?"): fish on the measuring board,
call it KEEP / TOO SHORT / PROTECTED in 6 seconds. 4 out of 5 to pass. Failing is free.

----------------------------------------------------------------------------
THE MAP (San Diego)
----------------------------------------------------------------------------
  Mission Beach       FREE   sand, halibut + rays. Worst place to be after rain.
  Mission Bay Jetty   $5     rocks, boats roaring overhead, Lobster Night.
  La Jolla Cove       $5     MARINE RESERVE: camera only. Seals and sea lions. Pocket change.
  Point Loma Kelp     $120   charter boat. Needs a speargun. White seabass + yellowtail.
  Catalina Island     $90    ferry ride, clear water, garibaldi everywhere.
  Islas Todos Santos  $150   Baja. Mexican license, freedive only, 5 fish, no lobsters.
Broke (no trip you can take and under $50)? The map shows two paid shifts: DECKHAND for a
charter captain, or a GAME WARDEN ride-along. 8 measuring-board calls, $5 for each right one,
and a day goes by. No weapon and no money? Your buddy lends you his old pole spear.

RAIN: sometimes it rains overnight. For 3 days the shore sites (Mission Beach, the Jetty,
La Jolla) are dirty: brown water, trash, fewer fish, and a chance you get sick
(doctor -$60 and 2 days in bed). Boat trips aren't affected.

----------------------------------------------------------------------------
GEAR (every item changes the game)
----------------------------------------------------------------------------
  Pole Spear $40          close fish only, no reload (you start with one)
  Speargun $180           near + far fish, R to reload. Required for the charter.
  Dive Light $60          without it, night dives are almost pitch black
  Lobster Gauge $10       measure bugs. Keeping a bug without one = citation
  Lobster Bag $25         without it you carry one bug in your hand and the trip ends
  Float + Dive Flag $45   half the shark visits, and the float line keeps your gun
  Freedive Fins $90       +3 seconds of breath hold
  Underwater Camera $150  unlocks La Jolla photo dives
  Freediving Course $120  +2 seconds of breath hold (quiz)
  CA Fishing License $50  required to take fish or lobster in CA (quiz)
  Lobster Report Card $30 required to keep lobsters, unlocks Lobster Night (quiz)
  Mexico Fishing License $40   unlocks Baja (quiz)

----------------------------------------------------------------------------
DIVING
----------------------------------------------------------------------------
Each trip is 4 or 5 breath holds of 20 seconds (23 with fins, 25 with fins + course).
  Arrow keys   aim
  SPACE        shoot / thrust  -  grab (Lobster Night)  -  HOLD to focus the camera
  E            go up for air (after the last breath hold: head in and sell)
  Q            on the surface: ask your buddy / the captain about sizes and limits
  SPACE        at the surface: drop again. Rest until the bar is full or your next
               breath hold is shorter. Run out of air underwater = blackout, catch lost.
  W A S D      move your dive light (night)
  G            grab a lobster on a night spearfishing dive
  K / X        keep / release the lobster you're measuring
  R            reload the speargun
  P            pause          M   mute / unmute

Hover your crosshair on a fish to see its name and estimated size. YOU decide if it's legal.

RULES (the warden checks your catch at the dock, fines you AND takes the gear you used)
  - Protected: garibaldi, giant sea bass, white shark, yelloweye rockfish, seals, sea lions. $250
  - Size limits: kelp bass 14 in., sheephead 12, halibut 22, white seabass 28. Short = $120
  - Bag limits: sheephead 2, white seabass 3, kelp bass 5, halibut 5, scorpionfish 5.
    Mexico: 5 fish total per day. Over the limit = $120
  - Lobsters: hands only ($150 if speared), 3-1/4 in. carapace ($120 if short), limit 7,
    report card ($100) and gauge ($80). Don't blind them: the center of your light makes
    them bolt in about 3 seconds, the edge of the beam about 6.
  - THE TAXMAN: when you have fish on your stringer, a shark may swim straight at you.
    Keep your crosshair on him until the ring fills and he turns away (or shoot him).
    Ignore him and he steals your whole catch (30% chance he takes your gun too, no float line).
  - SET WAVES (shore dives): a big wave can roll in while you breathe up. SPACE to duck dive.
    Get rolled with no float line and it's a coin flip whether you keep your gun.
  - BONUSES: clean catch +15% (min $5), a full limit of one species +$20 (Mexico 5 fish +$25,
    7 lobsters +$40), every trophy-size fish or 4-1/4 in. lobster +$25.
  - LA JOLLA PHOTO DIVES: frame animals in the brackets, hold SPACE, let go when the needle
    is in the green. 6 shots, max $6 a photo, repeats of the same animal sell for half.
  - Real rules change: always check current CDFW (and CONAPESCA in Mexico) regulations.

----------------------------------------------------------------------------
FILES (src/goneFishing)
----------------------------------------------------------------------------
  View4_1 (run this)  Controller4_1  Model4_1  Assets4_1  Sound4_1
  SaveGame4_1  TripReport4_1  Trip4_1  DiveSite4_1  Gear4_1  Achievement4_1  Quiz4_1
  Species4_1  Weapon4_1  DiveTime4_1  GameMode4_1
  Entity4_1  FishEntity4_1  PlayerEntity4_1  FlashLightEntity4_1  LobsterEntity4_1
  SharkEntity4_1  Bubble4_1  Scenery4_1
  GamePanel4_1  GameButton4_1  LoadingScreen4_1  DisplayAnimation4_1 (title)
  MapScreen4_1  DiveShop4_1  QuizScreen4_1  LogbookScreen4_1  TripSetup4_1
  DisplayLesson4_1  TravelScreen4_1  AnimateDive4_1  AnimateDayTime4_1  AnimateNightTime4_1
  DisplayGame4_1  EndScene4_1  EndSceneSushi4_1  EndScenePhotos4_1  EndSceneGameWarden4_1
  EndSceneBlackOut4_1  SickScreen4_1  UltimateScreen4_1
Your career is saved in your home folder: .gonefishin41_save.properties
