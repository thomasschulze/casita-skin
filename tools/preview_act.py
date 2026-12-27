"""The options for how the preview draws an act, for render_preview.py and the preview skill's compare.py."""
import re


def add_look_options(parser):
    """Adds the options that change how an act looks to {parser}."""
    look = parser.add_argument_group('how the acts are drawn, only with --act or --acts')
    look.add_argument('--weather', metavar='NAME', help='in this weather, a constant of the Weather enum in any case; none by default, or for an act that shows a mood the first that brings it')
    hour = look.add_mutually_exclusive_group()
    hour.add_argument('--night', action='store_true', help='at night; by default only an act that needs the night sky, or any in CLEAR_NIGHT')
    hour.add_argument('--sun', metavar='DEGREES', type=float, help='under the setting sun at so many degrees above the horizon, -90 to 90; the day without it is 30')
    look.add_argument('--date', metavar='MM-DD', help='in the season of this day in the north; in no season by default')
    look.add_argument('--size', metavar='WxH', help='on a screen of this size in pixels, each side 100 to 9999, such as 1080x1920; 1280x800 by default')
    look.add_argument('--no-soft-light', action='store_true', help='as with the setting Soft light off')


def look_of(args):
    """What {args} say of the look: the options for RenderPreview, and the name of the pictures, '' without options.

    The name can stand in a path whatever was typed: RenderPreview checks the values only later.
    """
    options, names = [], []
    if args.weather is not None:
        options += ['--weather', args.weather]
        names.append(args.weather)
    if args.night:
        options.append('--night')
        names.append('night')
    if args.sun is not None:
        # 5 and 5.0 are one sun, and so are 0 and -0.
        sun = f'{args.sun + 0.0:g}'
        options += ['--sun', sun]
        names.append(f'sun{sun}')
    if args.date is not None:
        options += ['--date', args.date]
        names.append(args.date)
    if args.size is not None:
        options += ['--size', args.size]
        names.append(args.size)
    if args.no_soft_light:
        options.append('--no-soft-light')
        names.append('no-soft-light')
    return options, re.sub(r'[^a-z0-9.]+|(?<![0-9])\.', '-', '-'.join(names).lower())
