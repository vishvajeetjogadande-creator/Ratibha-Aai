RATIBHA AI – Android Starter v0.4
================================

या प्रोजेक्टमध्ये सध्या उपलब्ध:
- मराठी chat interface
- Android SpeechRecognizer द्वारे voice input (फोन/Google speech सेवा उपलब्ध असणे आवश्यक)
- Android TextToSpeech द्वारे उत्तर वाचून दाखवणे (मराठी voice data फोनमध्ये उपलब्ध असल्यास)
- फोनवर स्थानिक chat history आणि नावाची प्राथमिक memory
- chat history साफ करण्याची सुविधा
- तारीख सांगण्याची प्राथमिक offline सुविधा
- chat मधील नवीन संदेश आल्यावर खाली auto-scroll

महत्त्वाच्या मर्यादा:
- हा अजून पूर्ण generative AI assistant नाही. सध्याचा localReply हा keyword-आधारित offline demo आहे.
- ChatGPT/Gemini सारखी उत्तरे मिळवण्यासाठी सुरक्षित server/backend आणि AI provider API जोडणे आवश्यक आहे. API key थेट Android APK मध्ये ठेवू नका.
- Marathi TTS चा आवाज Android फोनमध्ये install केलेल्या speech engine आणि voice data वर अवलंबून आहे. स्वतंत्र custom महिला आवाज यात bundled नाही.
- सतत ऐकणारे “Hey Ratibha”, screen-off background listening आणि final production APK अजून implement/test केलेले नाही.

Build:
1. Android Studio मध्ये हा folder उघडा.
2. Gradle sync पूर्ण होऊ द्या.
3. Build > Build Bundle(s) / APK(s) > Build APK(s).
4. APK app/build/outputs/apk/debug/ मध्ये मिळेल.

Version: 0.4 (source project)
Package: com.ratibha.ai
Minimum Android: 6.0 (API 23)
