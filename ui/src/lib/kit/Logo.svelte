<script module lang="ts">
	// Ztunes's mark: a red disc with a black Z (scripts/brand/final.py). The master
	// (assets/brand/ztunes.svg) puts it on a black tile for the app icons; in the app it is
	// drawn without the tile. These lines are rewritten by scripts/brand/gen-brand.py ship.
	export const MARK_D = 'M28 28H72V39H28ZM28 61H72V72H28ZM56 28H72L44 72H28Z'; // gen-brand
	export const MARK_DISC = '#fe3535'; // gen-brand
	export const MARK_INK = '#000000'; // gen-brand
	export const MARK_R = 40; // gen-brand
</script>

<script lang="ts">
	/** The mark at `size` px (the disc's diameter). */
	let { size = 32, class: className = '' }: { size?: number; class?: string } = $props();
	const box = `${50 - MARK_R} ${50 - MARK_R} ${MARK_R * 2} ${MARK_R * 2}`;
</script>

<svg width={size} height={size} viewBox={box} aria-hidden="true" class="shrink-0 {className}">
	<circle cx="50" cy="50" r={MARK_R} fill={MARK_DISC} />
	<path fill={MARK_INK} d={MARK_D} />
</svg>
