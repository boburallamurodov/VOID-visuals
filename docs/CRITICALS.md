# Criticals: nima o'zgardi

Eski versiya: yerdagi o'yinchi zarba berganda 2 yoki 3 ta pozitsiya paketini yuborar edi, boshqa hech narsa tekshirilmasdi.

## Yangi versiya
1. **O'yinchi + mob.** Nishon turlari alohida yoqiladi: Players, Hostile mobs, Passive mobs. Armor stand va jonsiz narsalar o'tkazib yuboriladi.
2. **Sprint to'g'ri hal qilinadi.** Serverda crit faqat sprint qilmayotganda hisoblanadi. Eski kod sprint paytida ham paket yuborardi, lekin crit chiqmasdi.
   Endi: zarbadan oldin serverga "sprint to'xtadi" paketi yuboriladi (`Stop sprint on hit`), keyingi tickda sprint qaytsa serverga "sprint boshlandi" yuboriladi. Shunda server va klient holati mos qoladi.
3. **Faqat server crit beradigan paytda ishlaydi.** Yerda turish, suvda/lavada/narvonda emas, ko'rlik yo'q, otda emas, uchmayapti.
4. **Attack cooldown.** `Only when charged` yoqilgan bo'lsa, zarba kuchi `Charge %` dan (standart 90%) kam bo'lsa paket yuborilmaydi (keraksiz paket yo'q).
5. **Shift ostida emas, shiftga urilmaydi.** Sakrash balandligi (0.12 blok) uchun bosh ustida joy bo'lmasa ishlamaydi, shunda serverdan orqaga tortilish (rubber-band) bo'lmaydi.
6. **`horizontalCollision`** endi haqiqiy qiymat bilan yuboriladi (avval doim `false`).
7. **`Min delay (ms)`**: paketlar orasidagi minimal vaqt.
8. **Aniq crit belgisi.** `canCrit()` endi sozlamalarni hisobga oladi, shuning uchun Crosshair va CritMarker faqat haqiqiy crit bo'lganda ishlaydi.

Rejimlar: `Packet` (2 paket), `MiniJump` (3 paket).

## ModuleManager.java'da bitta qator o'zgartiring
`isCrit(...)` ichida:
```java
// eski
if (criticals.enabled && criticals.canCrit(p)) return true;
// yangi
if (criticals.enabled && criticals.canCrit(p) && criticals.applies(target)) return true;
```
