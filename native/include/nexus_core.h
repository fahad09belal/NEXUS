#ifndef NEXUS_CORE_H
#define NEXUS_CORE_H

#ifdef __cplusplus
extern "C" {
#endif

#define NEXUS_APP_COUNT 6

typedef enum {
    NEXUS_KEY_NONE = 0,
    NEXUS_KEY_UP,
    NEXUS_KEY_DOWN,
    NEXUS_KEY_LEFT,
    NEXUS_KEY_RIGHT,
    NEXUS_KEY_SELECT,
    NEXUS_KEY_BACK,
    NEXUS_KEY_SOFT_LEFT,
    NEXUS_KEY_SOFT_RIGHT
} NexusKey;

typedef enum {
    NEXUS_SCREEN_HOME = 0,
    NEXUS_SCREEN_APP
} NexusScreen;

typedef struct {
    NexusScreen screen;
    unsigned char selected_app;
    unsigned char running_app;
    unsigned char locked;
} NexusState;

typedef struct {
    NexusScreen screen;
    unsigned char selected_app;
    unsigned char running_app;
    unsigned char locked;
    const char *title;
    const char *status;
} NexusView;

/* Pure C core: no operating-system calls, registers, or device I/O. */
void nexus_init(NexusState *state);
void nexus_dispatch(NexusState *state, NexusKey key);
void nexus_get_view(const NexusState *state, NexusView *view);
const char *nexus_app_name(unsigned int index);

#ifdef __cplusplus
}
#endif

#endif
