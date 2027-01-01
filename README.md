# تحدي العقل – Brain Challenge

مشروع لعبة **تحدي العقل (Brain Challenge)** لمنصتي **الويب (Web)** و**أندرويد (Android)** مع قسم **المتحف المصري التفاعلي** وصانع المعارض الافتراضية.

## هيكل المشروع الأساسي
```
Brain Challenge – تحدي العقل/
├── README.md
├── database/
│   └── schema.sql                 # مخطط PostgreSQL (يشمل اللغات الست وصانع المعارض)
├── openapi/
│   └── brain-challenge-openapi.yaml # مواصفات OpenAPI 3.0.3
└── src/
    └── index.ts                   # نقطة الدخول الأساسية لـ REST API (/api/v1)
```

## المواصفات التقنية المعتمدة
- **النمط:** RESTful API (JSON UTF-8)
- **الرابط الأساسي:** `/api/v1`
- **المصادقة:** JWT Bearer Token (`Authorization: Bearer <token>`)
- **قاعدة البيانات:** PostgreSQL
- **اللغات المدعومة (i18n):** العربية (`ar` - RTL)، الإنجليزية (`en`)، الفرنسية (`fr`)، الصينية المبسطة (`zh`)، الإسبانية (`es`)، الروسية (`ru`)
- **أوضاع اللعب:** `daily`, `quick`, `museum`, `survival`, `time_attack`
