# Privacy

With `host.read` the plugin reads only Voice Satellite's state, the voice level and the appearance settings; with
`voice.skin` and `overlay` it draws the voice skin. It gets no audio. For [room for results](voice-skin.md#room-for-results) it asks
for `voice.text`: with it, Kiosk Satellite also sends it what was said and answered, as far as **Voice Satellite >
Conversation** shows those lines. Of that, the plugin looks only at the names of the tools called and at whether the
text is an announcement; it does not read the command or the answer, keeps nothing and writes nothing to the log. It
sends nothing and needs no network. For the screensaver it asks for `screensaver`: it draws it, nothing more. Also with
`host.read`, through Kiosk Satellite's connection to Home Assistant, it reads the state and attributes of exactly the
chosen sun entity (such as `below_horizon` with its elevation and the times of sunrise and sunset), for the
screensaver's sky and for the light on Casita in the voice skin, and, if chosen, the state of the weather entity (such
as `rainy`) and of the music player (such as `playing`), each with the time of its last update, and nothing else from
Home Assistant; it calls no services and writes nothing it reads from them to the log. The moon's phase and the time of
year come from the device's clock alone, and the hemisphere from a switch, so no location is read.
