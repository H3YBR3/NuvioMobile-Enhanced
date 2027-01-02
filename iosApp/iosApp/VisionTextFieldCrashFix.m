#import <UIKit/UIKit.h>
#import <objc/runtime.h>

// Compose 1.13 lets its text input views pose as a UITextField through cmp_proxyTextField, which reads
// Kotlin state. On Apple Vision Pro, UIKit asks a view for its class while the view is still being
// created. That state does not exist yet, so every text field crashed the app
// (luqmanfadlli/NuvioMobile-Enhanced#422). Not posing as a UITextField only costs password AutoFill.
static id NuvioNoProxyTextField(id view, SEL selector) {
    return nil;
}

__attribute__((constructor))
static void NuvioPreventVisionTextFieldCrash(void) {
    // The check that triggers the crash. It is part of UIKit on visionOS.
    SEL visionCheck = sel_registerName("_forcesPerspectiveCorrectRendering");
    if (class_getInstanceMethod(objc_getClass("UIView"), visionCheck) == NULL) {
        return;
    }

    const char *names[] = {"CMPEditMenuView", "CMPTextInputView"};
    for (int index = 0; index < 2; index++) {
        Class viewClass = objc_getClass(names[index]);
        if (viewClass == Nil) {
            continue;
        }
        Method method = class_getInstanceMethod(viewClass, sel_registerName("cmp_proxyTextField"));
        if (method != NULL) {
            method_setImplementation(method, (IMP)NuvioNoProxyTextField);
        }
    }
}
