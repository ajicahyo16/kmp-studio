# **PROJECT BLUEPRINT — KMP UI STUDIO** 

## **1. Tujuan Project** 

Buat sebuah aplikasi desktop berbasis Compose Multiplatform yang berfungsi sebagai UI Studio untuk project Kotlin Multiplatform. 

Aplikasi ini bukan Android emulator atau iOS simulator. 

Fokus utama aplikasi adalah: 

- Menampilkan UI dari <mark>`commonMain` .</mark> 

- Menjalankan screen tanpa backend dan runtime mobile. 

- Menampilkan UI dalam frame berbagai model perangkat. 

- Mendukung Compose Hot Reload. 

- 

- Memungkinkan perpindahan screen secara instan. 

- 

- Memungkinkan pengujian berbagai state UI. 

- 

- Memungkinkan melihat beberapa device secara bersamaan. • Mempermudah pengembangan UI Android dan iOS tanpa device fisik. 

UI yang ditampilkan harus menggunakan composable production yang sama dengan Android dan iOS. 

# **2. Konsep Arsitektur** 

Gunakan struktur modular berikut: 

```
root
├── composeApp
│   ├── src
│   │   ├── commonMain
│   │   │   ├── ui
│   │   │   │   ├── screens
│   │   │   │   ├── components
│   │   │   │   ├── theme
│   │   │   │   └── navigation
│   │   │   ├── domain
│   │   │   ├── data
│   │   │   └── platform
│   │   │
│   │   ├── androidMain
│   │   ├── iosMain
│   │   └── desktopMain
```

1 

```
│   │
│   └── build.gradle.kts
│
├── ui-studio
│   ├── src
│   │   └── desktopMain
│   │       └── kotlin
│   │           ├── app
│   │           ├── canvas
│   │           ├── devices
│   │           ├── inspector
│   │           ├── registry
│   │           ├── previewdata
│   │           └── state
│   │
│   └── build.gradle.kts
│
├── settings.gradle.kts
└── build.gradle.kts
```

Module <mark>`ui-studio`</mark> harus bergantung pada module yang berisi shared UI. 

Contoh: 

```
dependencies{
implementation(project(":composeApp"))
}
```

Jangan duplicate screen di <mark>`ui-studio` .</mark> 

# **3. Prinsip Pemisahan UI dan Runtime** 

Setiap screen production harus dipisah menjadi: 

1. Screen UI murni. 

2. Route atau runtime wrapper. 

Contoh: 

```
@Composable
funTimelineScreen(
state:TimelineUiState,
```

2 

```
onAction:(TimelineAction)->Unit,
modifier:Modifier=Modifier
){
// Pure UI
}
```

Runtime wrapper: 

```
@Composable
funTimelineRoute(
viewModel:TimelineViewModel
){
valstatebyviewModel.state.collectAsState()
TimelineScreen(
state=state,
onAction=viewModel::onAction
)
}
```

UI Studio memakai langsung: 

```
TimelineScreen(
state=PreviewTimelineData.default,
onAction={}
)
```

Composable screen tidak boleh langsung tergantung pada: 

• Android Context. • Activity. • Android ViewModel. • iOS UIViewController. • Database. • Network request. • Authentication runtime. • Durable Object. • Neon. • Push notification. • Platform navigation controller. 

Semua dependency tersebut harus berada di Route, ViewModel, Repository, atau platform wrapper. 

3 

# **4. Main Desktop Application** 

Buat entry point: 

```
funmain()=application{
Window(
onCloseRequest=::exitApplication,
title="KMP UI Studio"
){
UiStudioApp()
}
}
```

Root layout: 

```
┌──────────────────────────────────────────────────────────────────┐
│ Toolbar                                                          │
├────────────────┬──────────────────────────────┬──────────────────┤
│ Sidebar        │ Device Canvas                │ Inspector        │
│                │                              │                  │
│ Screens        │                              │ Device           │
│ Components     │       Device Frame           │ Theme            │
│ Devices        │                              │ Orientation      │
│                │                              │ Preview State    │
├────────────────┴──────────────────────────────┴──────────────────┤
│ Status Bar                                                       │
└──────────────────────────────────────────────────────────────────┘
```

Gunakan layout dasar: 

```
@Composable
funUiStudioApp(){
Row(
modifier=Modifier.fillMaxSize()
){
StudioSidebar(
modifier=Modifier.width(240.dp)
)
StudioCanvas(
modifier=Modifier.weight(1f)
)
```

4 

```
StudioInspector(
modifier=Modifier.width(280.dp)
)
}
}
```

# **5. Studio State** 

Buat state utama: 

```
dataclassStudioState(
valselectedScreenId:String="timeline",
valselectedPreviewStateId:String="default",
valselectedDeviceIds:Set<String>=setOf("iphone-pro"),
valorientation:DeviceOrientation=DeviceOrientation.Portrait,
valtheme:StudioTheme=StudioTheme.System,
valscale:Float=0.8f,
valfontScale:Float=1f,
vallocale:String="id-ID",
valshowDeviceFrame:Boolean=true,
valshowSafeArea:Boolean=false,
valshowGrid:Boolean=false,
valshowSystemBars:Boolean=true,
valkeyboardVisible:Boolean=false,
valkeyboardHeightDp:Int=300,
valmultiDeviceMode:Boolean=false
)
```

Enum: 

```
enumclassDeviceOrientation{
Portrait,
Landscape
}
enumclassStudioTheme{
Light,
Dark,
System
}
```

State boleh dikelola menggunakan: 

5 

```
classStudioStateHolder{
varstatebymutableStateOf(StudioState())
privateset
```

```
funupdate(transform:(StudioState)->StudioState){
state=transform(state)
}
}
```

Tidak perlu ViewModel Android. 

# **6. Device Model** 

Buat model device berikut: 

```
dataclassDeviceModel(
valid:String,
valname:String,
valmanufacturer:String,
valplatform:DevicePlatform,
valportraitWidthDp:Float,
valportraitHeightDp:Float,
```

```
valdensity:Float,
```

```
valouterCornerRadiusDp:Float,
valscreenCornerRadiusDp:Float,
```

```
valsafeArea:DeviceInsets,
```

```
valsystemBars:DeviceSystemBars,
valcutout:DeviceCutout? =null,
valdefaultFontScale:Float=1f,
valcategory:DeviceCategory
)
```

Supporting models: 

6 

```
dataclassDeviceInsets(
valtopDp:Float,
valbottomDp:Float,
valstartDp:Float=0f,
valendDp:Float=0f
)
dataclassDeviceSystemBars(
valstatusBarHeightDp:Float,
valnavigationBarHeightDp:Float,
valnavigationType:NavigationType
)
enumclassDevicePlatform{
Android,
IOS,
Desktop
}
enumclassDeviceCategory{
Phone,
Tablet,
Foldable,
Custom
}
enumclassNavigationType{
Gesture,
ThreeButton,
None
}
```

Cutout: 

```
sealedinterfaceDeviceCutout{
```

```
dataclassDynamicIsland(
valwidthDp:Float,
valheightDp:Float,
valtopOffsetDp:Float
):DeviceCutout
dataclassCameraHole(
valdiameterDp:Float,
valtopOffsetDp:Float
):DeviceCutout
```

7 

```
dataclassNotch(
valwidthDp:Float,
valheightDp:Float
):DeviceCutout
}
```

# **7. Device Presets** 

Tambahkan preset awal berikut: 

```
Apple:
```

- `iPhone compact` 

- `iPhone standard` 

- `iPhone Pro` 

- `iPhone Pro Max` 

- `iPad compact` 

- `iPad standard` 

```
Android:
```

- `Pixel compact` 

- `Pixel standard` 

- `Pixel large` 

- `Galaxy compact` 

```
- Galaxy standard
- Galaxy Ultra
- Android tablet
```

```
- Small Android tablet
```

```
Foldable:
```

```
- Fold cover screen
```

- `Fold inner screen - Flip cover screen - Flip main screen` 

```
Responsive:
- Compact 360 × 800 dp
- Medium 600 × 900 dp
- Expanded 840 × 1100 dp
```

```
Custom:
```

```
- User defined width and height
```

8 

Preset tidak perlu mengklaim sebagai simulasi hardware yang sempurna. 

Preset hanya mewakili: 

- Viewport. 

- Aspect ratio. 

- Safe area. 

- Cutout. 

- Rounded corner. 

- System bar. 

- Density metadata. 

Gunakan logical dp sebagai ukuran utama. 

# **8. Device Registry** 

Buat object: 

```
objectDeviceRegistry{
valdevices:List<DeviceModel>=listOf(
// presets
)
funfindById(id:String):DeviceModel? {
returndevices.firstOrNull{it.id==id}
}
funbyCategory(category:DeviceCategory):List<DeviceModel>{
returndevices.filter{it.category==category}
}
}
```

Data device harus mudah ditambah tanpa mengubah Studio Canvas. 

# **9. Device Frame** 

Buat composable: 

```
@Composable
funDeviceFrame(
```

9 

```
device:DeviceModel,
orientation:DeviceOrientation,
scale:Float,
showFrame:Boolean,
showSystemBars:Boolean,
showSafeArea:Boolean,
showGrid:Boolean,
keyboardVisible:Boolean,
keyboardHeightDp:Int,
content:@Composable()->Unit
)
```

DeviceFrame harus: 

- Menghitung width dan height berdasarkan orientation. 

- Memberikan border dan shadow. 

- Memotong konten sesuai screen corner radius. • Menampilkan cutout. 

- Menampilkan status bar. 

- Menampilkan gesture indicator atau navigation bar. 

- Menampilkan safe-area overlay opsional. 

- Menampilkan grid overlay opsional. 

- Menampilkan keyboard mock opsional. 

- Menskalakan device tanpa mengubah logical layout internal. 

Jangan mengubah width dan height composable berdasarkan scale. 

Gunakan <mark>`graphicsLayer`</mark> untuk visual scaling. 

Contoh konsep: 

```
Box(
modifier=Modifier
.graphicsLayer{
scaleX=scale
scaleY=scale
}
.width(viewportWidth)
.height(viewportHeight)
)
```

Pastikan scale tidak menyebabkan clipping di parent canvas. 

10 

# **10. Simulated App Environment** 

Buat abstraction untuk environment yang dapat dipakai oleh production UI dan Studio. 

```
dataclassAppWindowInfo(
valwidthDp:Dp,
valheightDp:Dp,
valorientation:DeviceOrientation,
valplatform:DevicePlatform,
valfontScale:Float
)
```

Insets: 

```
dataclassAppInsets(
valtop:Dp,
valbottom:Dp,
valstart:Dp,
valend:Dp
)
```

Composition locals: 

```
valLocalAppWindowInfo=staticCompositionLocalOf{
AppWindowInfo(
widthDp=0.dp,
heightDp=0.dp,
orientation=DeviceOrientation.Portrait,
platform=DevicePlatform.Desktop,
fontScale=1f
)
}
valLocalAppInsets=staticCompositionLocalOf{
AppInsets(
top=0.dp,
bottom=0.dp,
start=0.dp,
end=0.dp
)
}
```

DeviceFrame harus menyediakan environment: 

11 

```
CompositionLocalProvider(
LocalAppWindowInfoprovideswindowInfo,
LocalAppInsetsprovidesappInsets
){
content()
}
```

Production Android dan iOS nantinya menyediakan nilai nyata dari platform. 

# **11. Screen Registry** 

Buat registry untuk semua screen yang bisa ditampilkan. 

```
dataclassStudioScreenDefinition(
valid:String,
valname:String,
valcategory:String,
valpreviewStates:List<StudioPreviewState>,
valcontent:@Composable(
previewStateId:String
)->Unit
)
```

Preview state: 

```
dataclassStudioPreviewState(
valid:String,
valname:String,
valdescription:String?=null
)
```

Registry: 

```
objectStudioScreenRegistry{
```

```
valscreens:List<StudioScreenDefinition>=listOf(
timelineDefinition,
profileDefinition,
roomDefinition,
composerDefinition,
notificationDefinition,
```

12 

```
shopDefinition
)
funfindById(id:String):StudioScreenDefinition? {
returnscreens.firstOrNull{it.id==id}
}
}
```

Contoh: 

```
valtimelineDefinition=StudioScreenDefinition(
id="timeline",
name="Timeline",
category="Feed",
previewStates=listOf(
StudioPreviewState("default","Default"),
StudioPreviewState("loading","Loading"),
StudioPreviewState("empty","Empty"),
StudioPreviewState("error","Error"),
StudioPreviewState("many-posts","Many Posts"),
StudioPreviewState("verified-user","Verified User")
),
content={stateId->
TimelineScreen(
state=TimelinePreviewData.forState(stateId),
onAction={}
)
}
)
```

# **12. Preview Data** 

Setiap screen harus memiliki fake preview data sendiri. 

Struktur: 

```
previewdata
```

- `├── TimelinePreviewData.kt` 

- `├── ProfilePreviewData.kt` 

- `├── RoomPreviewData.kt` 

13 

```
├── ShopPreviewData.kt
└── NotificationPreviewData.kt
```

Contoh: 

```
objectTimelinePreviewData{
funforState(id:String):TimelineUiState{
returnwhen(id){
"loading"->loading
"empty"->empty
"error"->error
"many-posts"->manyPosts
"verified-user"->verifiedUser
else->default
}
}
valdefault=TimelineUiState(
isLoading=false,
posts=samplePosts,
error=null
)
}
```

Fake data harus stabil dan deterministic. 

Hindari random data setiap recomposition. 

# **13. Sidebar** 

Sidebar memiliki dua bagian utama: 

- `Screens - Timeline` 

- `Public Feed` 

- `Trending` 

- `Chat List` 

- `Chat Room` 

- `Profile - Couple Profile - Notifications` 

- `Shop` 

14 

- `Leaderboard - Composer - Comment Sheet` 

- `Components - Post Card` 

- `Comment Item` 

- `User Avatar` 

- `Gift Effect - Navbar - Header` 

- `Badge` 

- `Button` 

- `Input` 

- `Modal` 

- `Bottom Sheet` 

Fitur sidebar: 

- Search screen. 

- Group berdasarkan category. 

- Highlight selected screen. 

- Collapse category. 

- Favorite screen. 

- Recent screens. 

- Shortcut keyboard untuk berpindah screen. 

Minimal implementasi awal cukup: 

- Search. 

- Category. • Screen selection. 

# **14. Inspector** 

Inspector di sisi kanan harus memiliki section berikut. 

## **Device** 

- Device selector. 

- Multi-device selector. 

- Portrait atau landscape. 

- Scale slider. 

- Fit to canvas. 

- Show atau hide device frame. 

15 

## **Appearance** 

- Light. • Dark. • System. • Font scale. • Locale. 

## **Environment** 

- Show safe area. • Show system bars. • Show grid. • Show keyboard. • Keyboard height. • Simulate compact width. • Simulate medium width. • Simulate expanded width. 

## **Screen State** 

- Default. • Loading. • Empty. • Error. • Long text. • Large dataset. • User verified. • User anonymous. • User online. • User offline. 

Pilihan Screen State harus mengikuti screen yang sedang dipilih. 

# **15. Canvas** 

Canvas harus mendukung dua mode. 

## **Single Device Mode** 

Menampilkan satu device di tengah. 

```
┌──────────────────────────────────────────┐
│                                          │
```

16 



<!-- Start of picture text -->
│             iPhone Pro                  │<br>│          ┌──────────────────┐            │<br>│          │                  │            │<br>│          │    App Screen    │            │<br>│          │                  │            │<br>│          └──────────────────┘            │<br>│                                          │<br>└──────────────────────────────────────────┘<br><!-- End of picture text -->

## **Multi-Device Mode** 

Menampilkan beberapa device sekaligus. 

|`┌─────────────────────────────────────────────────────────┐`<br>`│ iPhone Pro       Pixel Standard       Android Tablet│`<br>`│ ───────────    ───────────        ──────────────  │`|
|---|
|`┌┐    ┌┐        ┌┐`<br>`│ │           │    │           │        │              │  │`|
|<br>`│ │ Timeline│    │ Timeline│        │ Timeline│  │`|
|`│ │           │    │           │        │              │  │`|
|<br>`│ └───────────┘    └───────────┘        └──────────────┘  │`|
|<br>`└─────────────────────────────────────────────────────────┘`|



Gunakan: 

- 

- <mark>`LazyRow`</mark> untuk mode horizontal. 

- <mark>`LazyVerticalGrid`</mark> untuk gallery. 

- Scroll dan zoom. 

- Label nama device. 

- Label ukuran viewport. 

- Status selected device. 

Setiap device harus merender screen yang sama dan preview state yang sama. 

# **16. Auto Scale dan Fit to Canvas** 

Buat fungsi: 

```
funcalculateDeviceScale(
viewportWidthDp:Float,
viewportHeightDp:Float,
availableWidthPx:Float,
availableHeightPx:Float,
```

17 

```
density:Density,
paddingPx:Float
):Float
```

Aturan: 

- Device tidak boleh keluar canvas saat mode Fit. 

- Scale maksimal 1.0 secara default. 

- User dapat override scale hingga misalnya 1.5. • Scale minimal misalnya 0.25. 

Tambahkan pilihan: 

```
25%
50%
75%
100%
125%
Fit
```

# **17. Device Cutout Overlay** 

Buat composable: 

```
@Composable
funDeviceCutoutOverlay(
cutout:DeviceCutout?,
viewportWidth:Dp
)
```

Dynamic Island: 

- Rounded black pill. 

- Posisi tengah atas. 

- Tidak mengambil bagian dari layout production. 

- Hanya overlay visual. 

Camera hole: 

- Circle hitam. 

- Posisi tengah atas atau sesuai preset. 

18 

Notch: 

• Rounded rectangle dari sisi atas. 

Tambahkan toggle: 

```
Respect cutout in safe area: ON/OFF
```

# **18. System Bar Mock** 

Status bar minimal menampilkan: 

```
9:41          Wi-Fi   Battery
```

Android status bar minimal menampilkan: 

```
15:30         Signal Wi-Fi Battery
```

Gunakan icon sederhana atau vector lokal. 

System bar hanyalah visual mock. 

Jangan integrasikan API platform asli. 

Navigation bottom: 

• Gesture bar. • Three-button navigation. • None. 

# **19. Keyboard Simulation** 

Buat mock keyboard sederhana. 

```
@Composable
```

```
funSimulatedKeyboard(
height:Dp,
```

19 

```
platform:DevicePlatform
)
```

Ketika keyboard aktif: 

• Keyboard muncul sebagai overlay dari bawah. • User dapat memilih resize behavior: 

```
Resize content
Overlay content
Pan content
```

State: 

```
enumclassKeyboardBehavior{
Resize,
Overlay,
Pan
}
```

Tidak perlu membuat keyboard lengkap. 

Cukup blok visual dengan row tombol palsu. 

# **20. Responsive Layout Testing** 

UI tidak boleh membaca nama device. 

Jangan lakukan: 

```
if(device.name=="iPhone Pro"){
// special UI
}
```

Gunakan viewport: 

```
when{
width<600.dp->CompactLayout()
width<840.dp->MediumLayout()
```

20 

```
else->ExpandedLayout()
}
```

Buat: 

```
enumclassWindowWidthClass{
Compact,
Medium,
Expanded
}
```

Helper: 

```
funcalculateWindowWidthClass(width:Dp):WindowWidthClass{
returnwhen{
width<600.dp->WindowWidthClass.Compact
width<840.dp->WindowWidthClass.Medium
else->WindowWidthClass.Expanded
}
}
```

# **21. Theme** 

Shared theme harus dapat menerima pilihan Studio. 

```
@Composable
funAppTheme(
darkTheme:Boolean,
content:@Composable()->Unit
)
```

Di Studio: 

```
AppTheme(
darkTheme=studioState.theme==StudioTheme.Dark
){
selectedScreen.content(
studioState.selectedPreviewStateId
```

21 

```
)
```

```
}
```

Untuk System theme di desktop, boleh baca sistem desktop atau fallback ke light. 

# **22. Interaction** 

Screen di Studio tetap harus interaktif. 

Contoh: 

- Button dapat ditekan. 

- Bottom sheet dapat dibuka. 

- Tab dapat berpindah. 

- List dapat di-scroll. 

- Like dapat berubah secara lokal. 

- Composer dapat diketik. 

- Modal dapat muncul. 

- Animation tetap berjalan. 

Namun interaction tidak boleh memanggil backend. 

Gunakan local preview state: 

```
varisLikedbyremember{mutableStateOf(false)}
```

atau event simulator. 

Tambahkan optional event log: 

```
EVENTS
```

- `TimelineAction.PostClicked` 

- `TimelineAction.LikeClicked` 

- `TimelineAction.ProfileClicked` 

# **23. Studio Event Log** 

Buat panel sederhana untuk mencatat event dari screen. 

22 

```
dataclassStudioLoggedEvent(
valtimestamp:Long,
valsource:String,
valaction:String
)
```

Gunakan callback: 

```
TimelineScreen(
state=previewState,
onAction={action->
studioEventLogger.log(
source="Timeline",
action=action.toString()
)
}
)
```

Event log membantu menguji interaction tanpa backend. 

# **24. Hot Reload** 

Project harus disiapkan agar screen yang berasal dari shared UI dapat diperbarui saat file disimpan. 

Target utama adalah Desktop/JVM. 

Workflow: 

`1. Jalankan ui-studio. 2. Pilih screen. 3. Edit composable di commonMain.` 

`4. Save. 5. UI desktop reload. 6. Pertahankan state jika tooling memungkinkan.` 

UI Studio tidak perlu memiliki tombol reload manual pada versi awal. 

Namun toolbar boleh memiliki: 

23 

```
Reload Preview
Reset State
```

<mark>`Reset State`</mark> harus membuat ulang preview state yang sedang dipilih. 

# **25. Toolbar** 

Toolbar minimal: 

```
KMP UI Studio
[Screen Search] [Reload] [Reset State] [Single/Multi] [Theme]
```

Tambahkan status kecil: 

```
Timeline · iPhone Pro · 393 × 852 dp · 80%
```

# **26. Keyboard Shortcuts** 

Tambahkan shortcut desktop: 

```
Cmd/Ctrl + K    Search screen
Cmd/Ctrl + R    Reset preview state
Cmd/Ctrl + D    Toggle dark mode
Cmd/Ctrl + G    Toggle grid
Cmd/Ctrl + M    Toggle multi-device
Cmd/Ctrl + 0    Fit device
Cmd/Ctrl + +    Zoom in
Cmd/Ctrl + -    Zoom out
```

Gunakan API keyboard event Compose Desktop. 

# **27. Screenshot Export** 

Fitur ini opsional setelah MVP. 

24 

Tujuan: 

- Screenshot viewport device. 

- Screenshot tanpa outer device frame. 

- Screenshot dengan device frame. 

- Export PNG. 

- Nama file otomatis. 

Contoh nama: 

```
timeline_iphone-pro_dark_default.png
```

Fitur screenshot tidak perlu dibuat pada tahap pertama jika memperlambat MVP. 

# **28. Custom Device** 

Tambahkan dialog: 

```
Create Custom Device
Name:
Width:
Height:
Top inset:
Bottom inset:
Corner radius:
Platform:
Navigation type:
```

Custom device cukup disimpan di memory pada versi pertama. 

Tahap berikutnya dapat disimpan sebagai JSON lokal. 

# **29. Persist Studio Settings** 

Setelah MVP, simpan setting desktop seperti: 

- Screen terakhir. 

- Device terakhir. 

- Theme. 

- Scale. 

25 

- Multi-device selection. 

- Inspector width. 

- Sidebar width. 

Gunakan persistence desktop sederhana. 

Jangan gunakan database besar. 

# **30. Error Boundary** 

Jika sebuah preview gagal dirender, Studio tidak boleh crash total. 

Buat wrapper konseptual: 

```
@Composable
funStudioPreviewBoundary(
content:@Composable()->Unit
)
```

Jika exception tidak dapat ditangkap langsung di composable, minimal buat fallback state dan validasi registry agar null screen tidak menyebabkan crash. 

Tampilkan: 

```
Preview failed to render
Screen: Timeline
State: Error
```

# **31. MVP Scope** 

Implementasikan MVP dengan fitur berikut terlebih dahulu: 

1. Desktop window. 

2. Sidebar screen selector. 

3. Satu Device Canvas. 

4. Device selector. 

5. Portrait dan landscape. 

6. Scale selector. 

7. Light dan dark theme. 

8. Safe area simulation. 

26 

9. Screen registry. 

10. Preview state selector. 

11. Fake data. 

12. Timeline screen example. 13. Profile screen example. 

14. Chat room screen example. 

15. Compose Hot Reload compatibility. 

Jangan langsung membuat: 

- Screenshot exporter. • JSON import. • Plugin system. • Complex inspector. • Real emulator. • Runtime Android. • Runtime iOS. • Backend integration. • Network inspector. • Performance profiler. 

# **32. Tahapan Implementasi** 

## **Phase 1 — Studio Shell** 

Buat: 

- Desktop main. • Root three-panel layout. • StudioState. • Sidebar. • Canvas. 

- Inspector placeholder. 

## **Phase 2 — Device Engine** 

Buat: 

- DeviceModel. • DeviceRegistry. • DeviceFrame. • Orientation. • Scale. • Safe area. • Cutout. 

27 

- System bars. 

## **Phase 3 — Screen Engine** 

Buat: 

- StudioScreenDefinition. 

- StudioScreenRegistry. 

- Preview state model. 

- Preview data. 

- Screen switching. 

## **Phase 4 — Shared UI Integration** 

Integrasikan: 

- TimelineScreen. • ProfileScreen. 

- ChatRoomScreen. 

- CommentSheet. 

- Composer. 

Pastikan screen memakai pure UI pattern. 

## **Phase 5 — Multi-Device Mode** 

Tambahkan: 

- Multiple device selection. 

- Device gallery. 

- Shared preview state. 

- Fit scale per device. 

## **Phase 6 — Developer Utilities** 

Tambahkan: 

- Event log. 

- Keyboard shortcuts. 

- Reset state. 

- Grid overlay. 

- Keyboard simulation. 

- Screenshot export. 

28 

# **33. Acceptance Criteria MVP** 

MVP dianggap selesai jika: 

- Aplikasi desktop dapat dibuka. 

- User dapat memilih Timeline, Profile, dan Chat Room. 

- User dapat memilih minimal empat device preset. 

- User dapat mengganti portrait dan landscape. 

- User dapat mengganti light dan dark theme. 

- User dapat mengganti preview state. 

- Screen menggunakan composable dari shared UI. 

- Tidak ada duplicate screen khusus desktop. 

- Screen dapat berjalan tanpa backend. 

- List dapat di-scroll. 

- Button dapat ditekan. 

- Device frame tidak mengubah logical dp viewport. 

- Safe area dapat ditampilkan. 

- UI dapat diperbarui melalui Compose Hot Reload. 

- Studio tetap berjalan walaupun Android dan iOS app tidak sedang dijalankan. 

# **34. Coding Rules** 

Ikuti aturan berikut: 

- Gunakan Kotlin. 

- Gunakan Compose Multiplatform. 

- Gunakan Desktop/JVM sebagai host Studio. 

- Jangan gunakan Android emulator. 

- Jangan gunakan WebView. 

- Jangan render UI sebagai screenshot statis. 

- Jangan duplicate production composable. 

- Jangan memakai Android-specific class di shared screen. 

- Gunakan state immutable. 

- Gunakan sealed interface untuk action. 

- Gunakan fake deterministic data. 

- Gunakan nama class yang jelas. 

- Pisahkan device registry, screen registry, preview data, dan canvas. 

- Buat implementasi bertahap dan compileable. 

- Jangan membuat semua kode dalam satu file. 

- Setiap phase harus dapat dijalankan sebelum masuk ke phase berikutnya. 

29 

# **35. Output yang Saya Minta dari AI Coding Assistant** 

Kerjakan secara bertahap. 

Untuk setiap phase: 

1. Jelaskan file yang akan dibuat. 

2. Tampilkan struktur folder. 

3. Berikan kode lengkap per file. 

4. Pastikan import tersedia. 

5. Pastikan kode compile. 

6. Hindari placeholder yang tidak perlu. 

7. Jelaskan cara menjalankan. 

8. Berikan perintah Gradle. 

9. Jangan mengubah logic Android dan iOS yang sudah ada tanpa kebutuhan. 

10. Berhenti setelah satu phase selesai agar implementasi mudah diverifikasi. 

Mulai dari Phase 1: 

- Buat module <mark>`ui-studio` .</mark> 

- Tambahkan konfigurasi Gradle. 

- Buat desktop entry point. 

- Buat tiga panel utama. 

- Buat <mark>`StudioState` .</mark> 

- Buat sidebar dengan tiga screen dummy. 

- Buat canvas placeholder. 

- Buat inspector placeholder. 

- Pastikan aplikasi desktop dapat dijalankan. 

30 

