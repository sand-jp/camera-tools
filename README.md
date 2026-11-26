# Camera Tools

## English

**Camera Tools** puts every camera in one menu: a main camera in place of first person, a free camera, a detached camera, and as many saved third-person and placed cameras as you like.
Press one key, click a name, and the view changes. Fly the free camera to a good spot, then save that view as a new camera.

### This mod includes features that count as cheating

The free camera, the detached camera and placed cameras let you look through walls and far from your character. There is no switch that limits them.
Many servers forbid this. In multiplayer (online), check the server's rules first, and use it at your own risk.

### Cameras

- **Main camera**: takes the place of first person. It starts at the eyes, the same as the vanilla game, and can be moved and turned: a little up, over the shoulder, further back. With the character hidden it stays first person, with your hand; with the character shown it is drawn as third person. What you break, use and hit follows its center line, and the crosshair goes with it. How far it goes down while sneaking, and whether it stops at walls, are its own settings.
- **Third-person cameras**: follow your character from a saved place: distance, sideways and upward shift, and how far they are turned from where you look. Start with "Back" and "Front" (the game's own two), then add your own: over the shoulder, from above, from the side. They stop at walls (this can be switched off).
- **Placed cameras**: stay at a fixed place and direction in the world, like a security camera. Saved for each world and dimension. They can be placed far away, in chunks that are not loaded: what is there is shown as it is.
- **Free camera**: flies like a spectator, starting from the current view. The movement keys and the mouse move the camera, and your character stands still. Attack, use and pick block do nothing while it is on.
- **Detached camera**: the camera stays where the view is now, and the controls go back to your character. Detach from the free camera to leave it where you flew it and walk into the picture.
- **Zoom**: hold a key. The mouse wheel changes the magnification, which is remembered. Works with every camera, and beside other mods' zooms.

### One menu

- The menu key (F7) opens the menu. The main camera (✎ edits it), free camera and detach are in the top row, third-person cameras on the left, this dimension's placed cameras on the right.
- Click a name to look through that camera. Each camera has edit, move up, move down and delete.
- "Save View as Third-Person Camera" and "Save View as Placed Camera" save the view you have now. A third-person camera keeps the camera's place relative to your character, so set it up with the free camera and register it.
- The edit screen has the name and, for third-person cameras, sliders, with the view showing behind them as you change it. "Update to Current View" moves an existing camera to where you were looking. The main camera's page has a Reset that puts it back at the eyes.
- Two more keys step through the third-person cameras (B) and the placed cameras (N). F6, or the game's own perspective key (F5), goes back to the main camera. From the main camera, F5 goes on to the game's back and front views, then the main camera again. All keys can be changed in the game's controls.
- Set the main camera's key to the menu's own key, and that one key opens the menu at the main camera and goes back to it from any other camera.

### Other details

- Your held compass points as seen from the camera, not from your character, while one of these cameras is in use.
- Where sounds are heard from can be chosen: the camera (as in the vanilla game) or your character.
- Taking damage can bring you back to the main camera: always, from every camera except third-person ones (the default), or never.
- The coordinates of the free, placed and detached cameras can be shown in a corner of the screen (off by default).
- The HUD follows F1 as usual. Your hand is drawn only by the main camera with the character hidden; the other cameras are third-person views.
- Aiming from a moved main camera is worked out on your side only. The server still checks your reach from the eyes, so a camera far from them can aim at what the server will not let you reach.

### Settings

Open them from the menu, or from Mod Menu if it is installed: free camera speed and sprint, zoom, wall collision of the third-person cameras, sound, damage, aiming from the main camera, camera coordinates, and resetting the cameras. The main camera's own settings are on its edit page.

### Requirements

- Minecraft 26.1 to 26.3 (26.1.x has its own file), Fabric Loader 0.20.1 or later, Java 25.
- Client only. Nothing is needed on the server.
- Fabric API is not needed.
- Optional: Mod Menu, for opening the settings from the mod list.

### For other mods

While one of these cameras is in use, the game's own main camera holds its position and rotation, so a compass or a map that reads the main camera follows the screen without depending on this mod. `sand.cameratools.api.CameraToolsApi` gives the same (`position`, `yaw`, `pitch`), and whether a camera of this mod is in use.

### License

MIT.

---

## 日本語

**Camera Tools** は、すべてのカメラを1つのメニューにまとめる mod。一人称の代わりのメインカメラ、フリーカメラ、デタッチカメラに加えて、三人称カメラと置きカメラを好きな数だけ登録できる。
キーを1つ押し、名前をクリックすれば視点が替わる。フリーカメラで良い位置へ飛び、その視点を新しいカメラとして登録する。

### チートに当たる機能を含む

フリーカメラ、デタッチカメラ、置きカメラは、壁の向こうや、キャラクターから離れた場所を見られる。それを制限するスイッチは無い。
多くのサーバーはこれを禁止している。マルチプレイ(オンライン)では、先にそのサーバーのルールを確かめ、自分の責任で使うこと。

### カメラ

- **メインカメラ**:一人称の代わり。初めは目の位置でバニラと同じ。少し上、肩越し、少し後ろなどへ動かし、向きも変えられる。キャラクターを隠せば一人称のまま(手を描く)、表示すれば三人称として描く。壊す・使う・攻撃する先はその中心の線で決まり、照準もそれに合う。しゃがみで下がる幅と、壁で止まるかは、メインカメラだけの設定。
- **三人称カメラ**:登録した位置からキャラクターを追う。距離、横と上へのずれ、視線からの回り具合を持つ。初めは「後ろ」と「前」(バニラの2つと同じ)があり、肩越し、真上、真横などを自分で足せる。壁で止まる(設定で切れる)。
- **置きカメラ**:ワールドの決まった位置と向きに置く。監視カメラのように使える。ワールドとディメンションごとに保存する。読み込まれていない遠い場所にも置け、そこにある物をそのまま映す。
- **フリーカメラ**:今の視点から始まり、スペクテイターのように飛ぶ。移動キーとマウスはカメラを動かし、キャラクターは動かない。その間、攻撃・使用・ブロック選択は効かない。
- **デタッチカメラ**:カメラを今の視点に残し、操作をキャラクターへ戻す。フリーカメラからデタッチすれば、飛んだ先にカメラを置いたまま、その画面の中へ歩いて行ける。
- **ズーム**:キーを押している間。マウスホイールで倍率が変わり、その倍率は保存される。どのカメラでも使え、他の mod のズームとも並んで動く。

### 1つのメニュー

- メニューのキー(F7)でメニューが開く。上の行にメインカメラ(✎ で編集)・フリーカメラ・デタッチ、左に三人称カメラ、右にこのディメンションの置きカメラが並ぶ。
- 名前をクリックすると、そのカメラの視点になる。カメラごとに、編集・上へ・下へ・削除がある。
- 「今の視点を三人称カメラに登録」「今の視点を置きカメラに登録」は、今見ている視点を保存する。三人称カメラは、カメラとキャラクターの位置関係を保つので、フリーカメラで位置を決めてから登録する。
- 編集画面には名前と、三人称カメラならスライダーがあり、後ろに映る視点を見ながら変えられる。「現在の位置に更新」は、登録済みのカメラを、見ていた視点へ置き直す。メインカメラのページには、目の位置へ戻す「リセット」がある。
- 三人称カメラを順に切り替えるキー(B)と、置きカメラを順に切り替えるキー(N)がある。F6 か、バニラの視点切り替え(F5)でメインカメラへ戻る。メインカメラから F5 を押すと、バニラの後ろ、前、メインカメラの順に巡る。キーはすべて、ゲームの操作設定で変えられる。
- メインカメラのキーをメニューと同じキーにすると、メインカメラの時はメニューを開き、他のカメラの時はメインカメラへ戻る。

### その他

- これらのカメラの間、手に持ったコンパスは、キャラクターではなくカメラから見た向きを指す。
- 音の聞こえる位置を選べる:カメラ(バニラと同じ)か、キャラクター。
- ダメージを受けた時にメインカメラへ戻るかを選べる:常に、三人称カメラ以外から(初期値)、戻らない。
- フリー・置き・デタッチカメラの座標を、画面の隅に出せる(初期値はオフ)。
- HUD はいつも通り F1 に従う。手を描くのは、キャラクターを隠したメインカメラだけ。他のカメラは三人称の視点。
- 動かしたメインカメラからの狙いは、自分の側だけで決まる。サーバーは目から届くかを確かめるので、カメラを目から大きく離すと、狙えてもサーバーが届かないとすることがある。

### 設定

メニューから、または Mod Menu があればそこから開く:フリーカメラの速さとダッシュ、ズーム、三人称カメラの壁との当たり、音、ダメージ、照準をメインカメラ基準にするか、カメラ座標の表示、カメラの初期化。メインカメラだけの設定は、その編集ページにある。

### 動作環境

- Minecraft 26.1〜26.3(26.1.x は別のファイル)、Fabric Loader 0.20.1 以降、Java 25。
- クライアントのみ。サーバーには何も要らない。
- Fabric API は不要。
- 任意:Mod Menu(mod の一覧から設定を開く)。

### 他の mod 向け

これらのカメラの間、バニラのメインカメラがその位置と向きを持つ。メインカメラを読むコンパスや地図は、この mod に依存せずに画面の向きに合う。`sand.cameratools.api.CameraToolsApi` でも同じ値(`position` `yaw` `pitch`)と、この mod のカメラが使われているかを読める。

### ライセンス

MIT。
