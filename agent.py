import logging
import os

from dotenv import load_dotenv

from livekit import agents, rtc
from livekit.agents import Agent, AgentSession, RunContext, function_tool, room_io
from livekit.plugins import google, noise_cancellation

from instructions import AGENT_INSTRUCTIONS, AGENT_RESPONSE

load_dotenv()
logger = logging.getLogger("jarvis-agent")


class Assistant(Agent):
    def __init__(self, room: rtc.Room) -> None:
        super().__init__(instructions=AGENT_INSTRUCTIONS)
        self._room = room

    @function_tool()
    async def execute_mobile_command(self, context: RunContext, command: str) -> str:
        """Execute an action on the user's connected Android mobile device.

        Use this tool for opening apps (e.g., "open youtube", "open whatsapp", "open camera"),
        toggling flashlight ("flashlight on", "flashlight off"), adjusting volume ("volume up",
        "volume down", "mute"), media controls ("play music", "pause music", "next song"),
        alarms/timers ("set alarm for 7:30 am", "set timer for 5 minutes"), calls/SMS,
        searching YouTube/Google, navigation, or checking device status ("battery", "status").

        Args:
            command: A short, plain-English command string for the Android app to execute.
        """
        cleaned = command.strip()
        if not cleaned:
            return "No command provided."

        try:
            await self._room.local_participant.publish_data(
                cleaned.encode("utf-8"),
                reliable=True,
                topic="mobile_command",
            )
            logger.info("Sent mobile_command to device: %s", cleaned)
            return f"Sent command to the user's phone: {cleaned}"
        except Exception as exc:
            logger.exception("Failed to send mobile_command")
            return f"Failed to send command to the phone: {exc}"


async def entrypoint(ctx: agents.JobContext):
    await ctx.connect()

    session = AgentSession(
        llm=google.realtime.RealtimeModel(
            voice="Puck",
            temperature=0.8,
            instructions=AGENT_INSTRUCTIONS,
        )
    )

    await session.start(
        room=ctx.room,
        agent=Assistant(room=ctx.room),
        room_input_options=room_io.RoomInputOptions(
            noise_cancellation=noise_cancellation.BVC(),
        ),
    )

    await session.generate_reply(instructions=AGENT_RESPONSE)


if __name__ == "__main__":
    agents.cli.run_app(
        agents.WorkerOptions(
            entrypoint_fnc=entrypoint,
            num_idle_processes=0,
            load_threshold=0.95,
            port=int(os.environ.get("PORT", "8081")),
        )
    )
