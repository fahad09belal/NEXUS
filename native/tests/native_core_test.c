#include <assert.h>
#include <string.h>
#include "nexus_core.h"

int main(void)
{
    NexusState state;
    NexusView view;

    nexus_init(&state);
    assert(state.screen == NEXUS_SCREEN_HOME);
    assert(state.selected_app == 0);
    assert(strcmp(nexus_app_name(1), "Terminal") == 0);

    nexus_dispatch(&state, NEXUS_KEY_RIGHT);
    assert(state.selected_app == 1);
    nexus_dispatch(&state, NEXUS_KEY_SELECT);
    assert(state.screen == NEXUS_SCREEN_APP);
    assert(state.running_app == 1);
    nexus_get_view(&state, &view);
    assert(strcmp(view.title, "Terminal") == 0);

    nexus_dispatch(&state, NEXUS_KEY_BACK);
    assert(state.screen == NEXUS_SCREEN_HOME);
    nexus_dispatch(&state, NEXUS_KEY_BACK);
    assert(state.locked == 1);
    nexus_dispatch(&state, NEXUS_KEY_RIGHT);
    assert(state.locked == 1);
    nexus_dispatch(&state, NEXUS_KEY_SELECT);
    assert(state.locked == 0);

    return 0;
}
