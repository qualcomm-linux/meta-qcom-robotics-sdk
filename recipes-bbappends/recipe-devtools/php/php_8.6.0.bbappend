# Backport of meta-oe 8214a11d32 "php: fix build of the bundled xxHash with -Og".
# Under DEBUG_BUILD (-Og), php's bundled xxHash marks its XXH3 vector paths
# always_inline but only reaches them via function pointers, and does not drop
# the inline hints for -Og (it only does so for -O0/-fno-inline via __NO_INLINE__).
# GCC 14+ then errors: "inlining failed in call to always_inline
# 'XXH3_accumulate_512_*': function not considered for inlining". Upstream xxHash
# documents XXH_NO_INLINE_HINTS as the supported way to build with -Og.
# Drop this bbappend once the pinned meta-oe includes 8214a11d32.
CFLAGS += "${@oe.utils.vartrue('DEBUG_BUILD', '-DXXH_NO_INLINE_HINTS=1', '', d)}"
