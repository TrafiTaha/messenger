# SimpleMessenger - Architecture & Flow Diagrams

## Application Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                     UI LAYER (Presentation)                 │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────────┐  ┌──────────────────┐ ┌──────────────┐ │
│  │  MainActivity    │  │  ChatsFragment   │ │CallsFragment │ │
│  │                  │  │                  │ │              │ │
│  │ - TabLayout      │  │- Conv. List      │ │-  Placeholder│ │
│  │ - ViewPager2     │  │- RecyclerView    │ │              │ │
│  │ - FAB            │  │- Empty State     │ │              │ │
│  └──────────────────┘  └──────────────────┘ └──────────────┘ │
│                                                               │
│  ┌──────────────────────────────────────────────────────┐   │
│  │              ADAPTERS                                 │   │
│  │  ┌─────────────────┐      ┌─────────────────┐       │   │
│  │  │ConversationAdpt │      │MessageAdapter   │       │   │
│  │  │                 │      │                 │       │   │
│  │  │- Click listener │      │- Sent/Received  │       │   │
│  │  │- Long click     │      │- Status display │       │   │
│  │  │- Timestamp fmt  │      │- Time format    │       │   │
│  │  └─────────────────┘      └─────────────────┘       │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│              ViewModel/Repository LAYER                      │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────────┐  ┌──────────────────┐ ┌──────────────┐ │
│  │ ChatViewModel    │  │ConversationVM    │ │  AuthVM      │ │
│  │                  │  │                  │ │              │ │
│  │- Messages        │  │- Conversations   │ │- Auth state  │ │
│  │- LiveData        │  │- Loading logic   │ │- User info   │ │
│  │- Observers       │  │- Error handling  │ │              │ │
│  └──────────────────┘  └──────────────────┘ └──────────────┘ │
│                                                               │
│  ┌──────────────────────────────────────────────────────┐   │
│  │           REPOSITORIES                               │   │
│  │  ┌──────────────────────────────────────────────┐   │   │
│  │  │Repository Pattern                            │   │   │
│  │  │- Abstract data access                        │   │   │
│  │  │- Error handling                              │   │   │
│  │  │- Data transformation                         │   │   │
│  │  └──────────────────────────────────────────────┘   │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                DATA/SERVICE LAYER                            │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────────────────────────────────────────────┐   │
│  │         FIREBASE SERVICES                            │   │
│  │  ┌────────────┐  ┌────────────┐  ┌──────────────┐  │   │
│  │  │  Auth      │  │ Realtime   │  │  Storage     │  │   │
│  │  │ Service    │  │ Database   │  │  Service     │  │   │
│  │  │            │  │ Service    │  │              │  │   │
│  │  │- Login     │  │- Messages  │  │- Images      │  │   │
│  │  │- SignUp    │  │- Conversations├─ Profile pics│  │   │
│  │  │- Logout    │  │- Users     │  │- Media       │  │   │
│  │  └────────────┘  └────────────┘  └──────────────┘  │   │
│  └──────────────────────────────────────────────────────┘   │
│                              ↓                               │
│  ┌──────────────────────────────────────────────────────┐   │
│  │           ROOM LOCAL DATABASE                        │   │
│  │  ┌──────────┐  ┌──────────┐  ┌──────────────────┐  │   │
│  │  │  Users   │  │ Messages │  │ Conversations    │  │   │
│  │  │ Table    │  │ Table    │  │ Table            │  │   │
│  │  │          │  │          │  │                  │  │   │
│  │  │- Cache   │  │- Offline │  │- Quick access    │  │   │
│  │  │- Sync    │  │ storage  │  │- Timestamps      │  │   │
│  │  └──────────┘  └──────────┘  └──────────────────┘  │   │
│  └──────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                 EXTERNAL SERVICES                            │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  ┌──────────────────┐  ┌──────────────────┐ ┌──────────────┐ │
│  │   Firebase       │  │   Glide          │ │  OkHttp      │ │
│  │   Backend        │  │   Image Library  │ │  Networking  │ │
│  │   (Cloud)        │  │                  │ │              │ │
│  └──────────────────┘  └──────────────────┘ └──────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## User Flow Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                    APP STARTUP                                       │
└─────────────────────────────────────────────────────────────────────┘
                                ↓
                    ┌───────────────────────────┐
                    │   Firebase initialized?   │
                    └───────────────────────────┘
                      ↙                       ↘
                    NO                         YES
                    ↓                          ↓
    ┌──────────────────────┐      ┌──────────────────────┐
    │ Show Auth Screen     │      │Check user logged in?│
    │ (Login/Signup)       │      └──────────────────────┘
    └──────────────────────┘        ↙              ↘
                                   NO               YES
                                   ↓                ↓
                    ┌──────────────────┐    ┌──────────────────┐
                    │ Auth screen      │    │ Load Chats       │
                    │ (Wait for auth)  │    │ (Main Screen)    │
                    └──────────────────┘    └──────────────────┘
                           ↓                      ↓
                    ┌──────────────────┐    ┌──────────────────┐
                    │ Auth success?    │    │ Load Conversations
                    └──────────────────┘    │ Load user data   │
                      ↙              ↘      │ Setup listeners  │
                    YES              NO     └──────────────────┘
                    ↓                ↓             ↓
                    │         ┌──────────────┐    │
                    │         │ Show error   │    │
                    │         │ message      │    │
                    │         └──────────────┘    │
                    └─────────────────────────────┘
```

## Message Flow Diagram

```
┌─────────────────────────────────────────────────────────────────────┐
│                    SENDING A MESSAGE                                 │
└─────────────────────────────────────────────────────────────────────┘

User Input
    ↓
┌─────────────────────────────┐
│ Create Message Object       │
│ - messageId (UUID)          │
│ - conversationId            │
│ - senderId                  │
│ - messageText               │
│ - timestamp                 │
│ - status = SENDING (0)      │
└─────────────────────────────┘
    ↓
┌─────────────────────────────┐
│ Update UI with pending msg  │
│ - Add to RecyclerView       │
│ - Show "..." indicator      │
└─────────────────────────────┘
    ↓
┌─────────────────────────────┐
│ Save to Room Database       │
│ (Local persistence)         │
└─────────────────────────────┘
    ↓
┌─────────────────────────────┐
│ Upload to Firebase          │
│ /messages/{convId}/{msgId}  │
└─────────────────────────────┘
    ↓
    ├─→ Success?  ──→  Update status = SENT (1)
    │                   Display "✓"
    │
    └─→ Failed?   ──→  Update status = FAILED (-1)
                        Display "!" + Retry button

─────────────────────────────────────────────────────────────────────

                    RECEIVING A MESSAGE

Remote Database Update
    ↓
┌─────────────────────────────┐
│ Firebase Listener Triggered │
│ (Realtime Database)         │
└─────────────────────────────┘
    ↓
┌─────────────────────────────┐
│ Extract Message Data        │
│ - Parse Firebase snapshot   │
│ - Verify conversationId     │
└─────────────────────────────┘
    ↓
┌─────────────────────────────┐
│ Save to Local Database      │
│ (Room)                      │
└─────────────────────────────┘
    ↓
┌─────────────────────────────┐
│ Update LiveData             │
│ (Notify observers)          │
└─────────────────────────────┘
    ↓
┌─────────────────────────────┐
│ RecyclerView Updated        │
│ (Message displays on left)  │
└─────────────────────────────┘
    ↓
┌─────────────────────────────┐
│ Show Notification           │
│ (If app in background)      │
└─────────────────────────────┘
```

## Conversation Loading Flow

```
┌──────────────────────────────────────────────────────────────┐
│              LOAD CONVERSATIONS                              │
└──────────────────────────────────────────────────────────────┘
                        ↓
        ┌───────────────────────────────┐
        │ Get current user ID           │
        │ (From Firebase Auth)          │
        └───────────────────────────────┘
                        ↓
        ┌───────────────────────────────┐
        │ Query Firebase Database       │
        │ /conversations                │
        └───────────────────────────────┘
                        ↓
        ┌───────────────────────────────┐
        │ Filter by participant ID      │
        │ (User is in conversation)     │
        └───────────────────────────────┘
                        ↓
        ┌───────────────────────────────┐
        │ Sort by timestamp             │
        │ (Most recent first)           │
        └───────────────────────────────┘
                        ↓
        ┌───────────────────────────────┐
        │ Save to Room Database         │
        │ (For offline access)          │
        └───────────────────────────────┘
                        ↓
        ┌───────────────────────────────┐
        │ Update LiveData               │
        │ (Emit to observers)           │
        └───────────────────────────────┘
                        ↓
        ┌───────────────────────────────┐
        │ RecyclerView updated          │
        │ (Display conversations)       │
        └───────────────────────────────┘
                        ↓
        ┌───────────────────────────────┐
        │ Is list empty?                │
        └───────────────────────────────┘
         ↙                            ↘
       YES                             NO
        ↓                              ↓
   Show empty            ┌─────────────────────┐
   state message         │ Show conversations  │
                         │ with timestamps     │
                         │ and unread badges   │
                         └─────────────────────┘
```

## Data Entity Relationships

```
┌────────────────────────────────────────────────────────────┐
│                    DATA MODEL                              │
└────────────────────────────────────────────────────────────┘

        ┌─────────────────┐
        │     USER        │
        ├─────────────────┤
        │ userId (PK)     │
        │ username        │
        │ email           │
        │ displayName     │
        │ profileImageUrl │
        │ status          │
        │ isOnline        │
        │ lastSeenTs      │
        └─────────────────┘
              │ 1
              │
         has many
              │
              │
        ┌─────────────────┐         ┌──────────────────┐
        │  CONVERSATION  │◄────────┤   participantIds │
        ├─────────────────┤   many  └──────────────────┘
        │ convId (PK)     │
        │ conversationName │
        │ lastMessage     │
        │ lastMsgTs       │
        │ conversationType│
        │ createdAt       │
        │ participants[]  │
        └─────────────────┘
              │ 1
              │
         has many
              │
              │
        ┌──────────────────┐
        │    MESSAGE       │
        ├──────────────────┤
        │ msgId (PK)       │
        │ convId (FK)      │
        │ senderId         │
        │ senderName       │
        │ messageText      │
        │ timestamp        │
        │ isRead           │
        │ status (0-3,-1)  │
        │ type             │
        │ imageUrl         │
        │ replyToId        │
        └──────────────────┘

Relationships:
  User ---1:many---> Conversation
  User ---1:many---> Message (as sender)
  Conversation ---1:many---> Message
  Message ---many:1---> Message (self-reference for reply)
```

## State Management

```
┌────────────────────────────────────────────────────────────────┐
│                  STATE MANAGEMENT FLOW                         │
└────────────────────────────────────────────────────────────────┘

           UI Event (User Action)
                    ↓
      ┌──────────────────────────────┐
      │  Fragment / Activity          │
      │  (Observes UI State)          │
      └──────────────────────────────┘
                    ↓
      ┌──────────────────────────────┐
      │  ViewModel                    │
      │  (Holds State)                │
      │  - LiveData<Messages>         │
      │  - LiveData<Conversations>    │
      │  - LiveData<AuthState>        │
      └──────────────────────────────┘
                    ↓
      ┌──────────────────────────────┐
      │  Repository                   │
      │  (Fetches/Updates Data)       │
      └──────────────────────────────┘
                    ↓
      ┌──────────────────────────────┐
      │  Firebase / Room Database     │
      │  (Persists State)             │
      └──────────────────────────────┘
                    ↓
      ┌──────────────────────────────┐
      │  Data Emitted Back            │
      │  (LiveData.setValue)          │
      └──────────────────────────────┘
                    ↓
      ┌──────────────────────────────┐
      │  UI Automatically Updated     │
      │  (Observer pattern)           │
      └──────────────────────────────┘
```

## Lifecycle

```
┌────────────────────────────────────────────────────────────┐
│                 FRAGMENT LIFECYCLE                         │
└────────────────────────────────────────────────────────────┘

                onCreate()
                    ↓
            Create ViewModel
                    ↓
            onCreateView()
                    ↓
            Inflate layout
                    ↓
            onViewCreated()
                    ↓
            Setup RecyclerView
            Setup listeners
            Observe LiveData
                    ↓
            onStart()
                    ↓
            onResume()
                    ↓
        ┌──── USER INTERACTION ────┐
        │                          │
        │  setupSendButton()       │
        │  setupRecyclerView()     │
        │  loadMessages()          │
        │  loadConversations()     │
        │                          │
        └──────────────────────────┘
                    ↓
            onPause()
                    ↓
            onStop()
                    ↓
            onDestroyView()
                    ↓
            Remove listeners
            Clear observers
                    ↓
            onDestroy()
```

## Navigation Flow

```
┌────────────────────────────────────────────────────────────────┐
│                    NAVIGATION STRUCTURE                         │
└────────────────────────────────────────────────────────────────┘

                 MainActivity
                (Single Host)
                      │
         ┌────────────┼────────────┐
         │            │            │
         ↓            ↓            ↓
    ChatsFragment  CallsFragment  SettingsFragment
    (Tab 0)        (Tab 1)        (Tab 2)
         │
         ├── Conversation List
         │   (RecyclerView)
         │
         └── [Single Conversation]
             (Expandable detail)
             └── Message List
                 (RecyclerView)

Navigation Pattern: TabLayout + ViewPager2
Change via:
  - Tab click → ViewPager updates
  - Swipe → ViewPager updates
  - Navigation drawer (future)
```

---

**These diagrams show the complete architecture, data flow, and state management of SimpleMessenger.**
