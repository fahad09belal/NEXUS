#include "nexus_core.h"

static const char * const app_names[NEXUS_APP_COUNT] = {
    "Files", "Terminal", "Settings", "About", "Tools", "Power"
};

const char *nexus_app_name(unsigned int index)
{
    if (index >= NEXUS_APP_COUNT) return "Unknown";
    return app_names[index];
}

void nexus_init(NexusState *state)
{
    if (state == 0) return;
    state->screen = NEXUS_SCREEN_HOME;
    state->selected_app = 0;
    state->running_app = 0;
    state->locked = 0;
}

void nexus_dispatch(NexusState *state, NexusKey key)
{
    if (state == 0) return;

    if (state->locked) {
        if (key == NEXUS_KEY_SELECT || key == NEXUS_KEY_SOFT_LEFT)
            state->locked = 0;
        return;
    }

    if (state->screen == NEXUS_SCREEN_APP) {
        if (key == NEXUS_KEY_BACK || key == NEXUS_KEY_SOFT_RIGHT)
            state->screen = NEXUS_SCREEN_HOME;
        return;
    }

    switch (key) {
    case NEXUS_KEY_LEFT:
        state->selected_app = (unsigned char)
            ((state->selected_app + NEXUS_APP_COUNT - 1) % NEXUS_APP_COUNT);
        break;
    case NEXUS_KEY_RIGHT:
        state->selected_app = (unsigned char)
            ((state->selected_app + 1) % NEXUS_APP_COUNT);
        break;
    case NEXUS_KEY_SELECT:
    case NEXUS_KEY_SOFT_LEFT:
        state->running_app = state->selected_app;
        state->screen = NEXUS_SCREEN_APP;
        break;
    case NEXUS_KEY_BACK:
    case NEXUS_KEY_SOFT_RIGHT:
        state->locked = 1;
        break;
    default:
        break;
    }
}

void nexus_get_view(const NexusState *state, NexusView *view)
{
    if (state == 0 || view == 0) return;
    view->screen = state->screen;
    view->selected_app = state->selected_app;
    view->running_app = state->running_app;
    view->locked = state->locked;
    view->title = state->screen == NEXUS_SCREEN_HOME
        ? "NEXUS" : nexus_app_name(state->running_app);
    view->status = state->locked ? "Locked"
        : (state->screen == NEXUS_SCREEN_HOME ? "Ready" : "Running");
}
