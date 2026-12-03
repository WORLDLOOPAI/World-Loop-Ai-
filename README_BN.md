# WORLD LOOP AI — Android App Starter

এটি WORLD LOOP AI-এর প্রথম Android APK project source।

## এখন যা কাজ করে
- Futuristic dark blue/purple UI
- Android SpeechRecognizer দিয়ে বাংলা voice input
- Android Text-to-Speech দিয়ে বাংলা উত্তর
- YouTube, Camera, Settings খোলা
- Battery percentage দেখা
- Gemini API key যোগ করলে AI chat (ইন্টারনেট প্রয়োজন)

## APK বানানোর সহজ পদ্ধতি (Android Studio)
1. কম্পিউটারে Android Studio ইনস্টল করো।
2. ZIP extract করে `WORLD_LOOP_AI` folder Android Studio-তে Open করো।
3. Gradle sync শেষ হতে দাও। Android SDK Platform 35 এবং JDK 17 ইনস্টল থাকতে হবে।
4. `Build > Build Bundle(s) / APK(s) > Build APK(s)` চাপো।
5. APK সাধারণত `app/build/outputs/apk/debug/app-debug.apk`-এ তৈরি হবে।
6. APK ফোনে নিয়ে install করো। প্রথমবার microphone permission Allow করো।

## Termux ব্যবহার
Termux-এ Python/স্ক্রিপ্ট চালানো আর Android APK compile করা আলাদা কাজ। শুধু `pkg install python` দিয়ে APK তৈরি হয় না। APK build করতে Android SDK, Gradle এবং JDK দরকার; এই starter project Android Studio দিয়ে build করার জন্য প্রস্তুত।

## Gemini API
1. Google AI Studio থেকে নিজের API key তৈরি করো।
2. অ্যাপের AI Configuration অংশে key বসিয়ে Save করো।
3. API key গোপন রাখবে; কাউকে পাঠাবে না এবং public repository-তে রাখবে না।
4. API quota/model availability অনুযায়ী Gemini request ব্যর্থ হতে পারে। তখন key, internet এবং model availability পরীক্ষা করো।

## নিরাপত্তা ও সীমাবদ্ধতা
- প্রথম সংস্করণে voice recognition চালু করতে অ্যাপ খোলা থাকতে হবে; এটি always-on wake word নয়।
- ফোনের সব Settings বা সব অ্যাপ নিয়ন্ত্রণ করা হয় না। শুধু তালিকাভুক্ত action আছে।
- Gemini key এই ডিভাইসের WebView local storage-এ থাকে। Production app-এর জন্য secure backend ব্যবহার করা উচিত।
- এটি source project, আগে থেকে build করা APK নয়।


## শুধু মোবাইল দিয়ে APK বানানো (কম্পিউটার ছাড়াই)

এই প্রজেক্টে GitHub Actions workflow যোগ করা আছে। GitHub-এর cloud runner APK build করবে; তোমার ফোনে শুধু upload ও download করতে হবে।

### পদ্ধতি
1. ফোনের browser-এ GitHub account খুলে New repository তৈরি করো। নাম দাও `WORLD-LOOP-AI`; Public বা Private যেকোনোটি।
2. Termux-এ ZIP-টি Download ফোল্ডারে রাখো, তারপর:
   ```bash
   pkg install git unzip -y
   cd ~/storage/downloads
   unzip WORLD_LOOP_AI_Android_Project.zip
   cd WORLD_LOOP_AI
   ```
   ZIP অন্য জায়গায় থাকলে সেই path ব্যবহার করবে।
3. GitHub repository-র HTTPS URL কপি করে নিচের জায়গায় বসাও:
   ```bash
   git init
   git branch -M main
   git add .
   git commit -m "Build WORLD LOOP AI Android app"
   git remote add origin https://github.com/YOUR-USERNAME/WORLD-LOOP-AI.git
   git push -u origin main
   ```
   `YOUR-USERNAME`-এর জায়গায় নিজের GitHub username বসাবে। GitHub password নয়—প্রয়োজনে Personal Access Token ব্যবহার করতে হবে।
4. GitHub repo-তে Actions tab খুলে `Build WORLD LOOP AI APK` workflow সফল হওয়া পর্যন্ত অপেক্ষা করো।
5. সফল run খুলে Artifacts থেকে `WORLD-LOOP-AI-debug-apk` download করো। ZIP extract করলে `app-debug.apk` পাবে।
6. APK-তে tap করে install করো। Android জিজ্ঞেস করলে browser/file manager-এর জন্য Install unknown apps অনুমতি দাও—শুধু নিজের তৈরি APK-র ক্ষেত্রে।

**নোট:** Cloud build-এর জন্য GitHub account ও internet লাগবে। GitHub Actions বন্ধ থাকলে repository Settings → Actions-এ Actions enable করো। এই workflow debug APK বানায়; Play Store release signing নয়।


## Version 1.1 - Added tools
- Alarm app launch
- Calendar event screen launch
- Maps and browser launch
- Date/time response
- Google web search
- Basic calculator
- Local notes saved in the app
- Bengali voice command shortcuts for supported actions

Some functions need the relevant Android app installed. This starter does not provide always-listening wake word, background automation, direct Wi-Fi toggling, or unrestricted phone control. Gemini chat needs a valid API key and internet access.
