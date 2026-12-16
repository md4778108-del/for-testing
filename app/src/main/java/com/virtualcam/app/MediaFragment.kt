package com.virtualcam.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.virtualcam.app.databinding.FragmentMediaBinding

class MediaFragment : Fragment() {

    private var _binding: FragmentMediaBinding? = null
    private val binding get() = _binding!!

    private lateinit var controller: VirtualCamController
    private var exoPlayer: ExoPlayer? = null

    private val pickVisualMedia = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) return@registerForActivityResult
        runCatching {
            requireContext().contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val mime = requireContext().contentResolver.getType(uri).orEmpty()
        val type = if (mime.startsWith("video/")) FeedMediaType.VIDEO else FeedMediaType.PHOTO
        controller.saveCustomMedia(uri, type)
        renderPreview(uri, type)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMediaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        controller = VirtualCamController(requireContext())

        binding.btnPickPhoto.setOnClickListener {
            pickVisualMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.btnPickVideo.setOnClickListener {
            pickVisualMedia.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
            )
        }
        binding.btnPlayPause.setOnClickListener {
            val player = exoPlayer ?: return@setOnClickListener
            if (player.isPlaying) {
                player.pause()
                binding.btnPlayPause.text = "Play"
            } else {
                player.play()
                binding.btnPlayPause.text = "Pause"
            }
        }
        binding.btnRestart.setOnClickListener {
            exoPlayer?.seekTo(0)
            exoPlayer?.play()
            binding.btnPlayPause.text = "Pause"
        }
        binding.switchMirror.isChecked = controller.isMirrorFeed()
        binding.switchMirror.setOnCheckedChangeListener { _, isChecked ->
            controller.setMirrorFeed(isChecked)
            val scaleX = if (isChecked) -1f else 1f
            binding.ivPhotoPreview.scaleX = scaleX
            binding.playerViewPreview.scaleX = scaleX
        }

        restoreSavedMedia()
    }

    private fun restoreSavedMedia() {
        val uri = controller.getCustomMediaUri() ?: return
        val type = controller.getCustomMediaType()
        if (type != FeedMediaType.NONE) {
            renderPreview(uri, type)
        }
    }

    private fun renderPreview(uri: Uri, type: FeedMediaType) {
        releasePlayer()
        binding.tvEmptyState.visibility = View.GONE
        val mirrorScale = if (controller.isMirrorFeed()) -1f else 1f

        when (type) {
            FeedMediaType.PHOTO -> {
                binding.playerViewPreview.visibility = View.GONE
                binding.ivPhotoPreview.visibility = View.VISIBLE
                binding.ivPhotoPreview.scaleX = mirrorScale
                binding.ivPhotoPreview.setImageURI(uri)
                binding.tvFeedCaption.text = "Photo loaded — shown only inside VirtualCam"
            }
            FeedMediaType.VIDEO -> {
                binding.ivPhotoPreview.visibility = View.GONE
                binding.playerViewPreview.visibility = View.VISIBLE
                binding.playerViewPreview.scaleX = mirrorScale
                exoPlayer = ExoPlayer.Builder(requireContext()).build().also { player ->
                    binding.playerViewPreview.player = player
                    player.setMediaItem(MediaItem.fromUri(uri))
                    player.repeatMode = Player.REPEAT_MODE_ALL
                    player.volume = 0f
                    player.prepare()
                    player.play()
                }
                binding.tvFeedCaption.text = "Looping video — shown only inside VirtualCam"
                binding.btnPlayPause.text = "Pause"
            }
            FeedMediaType.NONE -> Unit
        }
    }

    private fun releasePlayer() {
        exoPlayer?.release()
        exoPlayer = null
    }

    override fun onDestroyView() {
        super.onDestroyView()
        releasePlayer()
        _binding = null
    }
}
