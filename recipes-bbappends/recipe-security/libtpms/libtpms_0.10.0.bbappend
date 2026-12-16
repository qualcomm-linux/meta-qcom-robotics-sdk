FILESEXTRAPATHS:prepend := "${THISDIR}/files:"

# GCC shipped in oe-core >= 16a03ed flags several variables in libtpms 0.10.0
# as -Wmaybe-uninitialized. The recipe's own AM_CFLAGS carry -Werror, which
# promotes these to hard build failures.
#
# The patch below fixes the three confirmed cases where the variable is
# genuinely uninitialized on some paths (real bugs worth fixing upstream).
# The CFLAGS line demotes any remaining -Wmaybe-uninitialized instances from
# error to warning so new upstream code does not silently re-break the build.
# -Wno-error=X beats -Werror in GCC regardless of command-line order.
SRC_URI:append = " file://0002-fix-maybe-uninitialized-offset-in-USER_NVRAM_Unmarsh.patch"
CFLAGS:append = " -Wno-error=maybe-uninitialized"
